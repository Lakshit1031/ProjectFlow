import React,{useState,useEffect} from "react";
import {ArrowLeft,RefreshCw,Plus,Wallet,Download,CheckCircle2,Clock3,Search,Trash2} from "lucide-react";
import {api} from "./api";
const money=n=>n==null?"—":Number(n).toLocaleString("en-IN",{style:"currency",currency:"INR",maximumFractionDigits:2});
const words=s=>s.toLowerCase().replaceAll("_"," ");
const categories=["LABOR","SOFTWARE","EQUIPMENT","TRAVEL","OTHER"];
function Category(){return <select name="category" className="form-select">{categories.map(c=><option key={c} value={c}>{words(c)}</option>)}</select>}
function Metric({label,value,detail}){return <div className="panel metric"><span>{label}</span><strong>{value}</strong>{detail&&<small>{detail}</small>}</div>}
function FormDialog({Dialog,title,close,save,children,action}){
 const [busy,B]=useState(false),[error,E]=useState("");
 async function submit(e){e.preventDefault();B(true);E("");try{await save(Object.fromEntries(new FormData(e.currentTarget)));close()}catch(ex){E(ex.message)}finally{B(false)}}
 return <Dialog title={title} close={()=>!busy&&close()}><form onSubmit={submit}>{children}{error&&<div className="alert alert-danger mt-3" role="alert">{error}</div>}<button className="btn btn-primary w-100 mt-4" disabled={busy}>{busy?"Saving…":action}</button></form></Dialog>
}
function csvDownload(name,rows){
 const cell=v=>{let s=String(v??"");if(/^[=+\-@\t\r]/.test(s))s="'"+s;return '"'+s.replaceAll('"','""')+'"'};
 const blob=new Blob([rows.map(r=>r.map(cell).join(",")).join("\r\n")],{type:"text/csv;charset=utf-8"});
 const url=URL.createObjectURL(blob),a=document.createElement("a");a.href=url;a.download=name;a.click();setTimeout(()=>URL.revokeObjectURL(url),1000);
}
export default function Resources({project,me,Dialog,close}){
 const manager=me.role==="ROLE_MANAGER"&&project.managerId===me.id,employee=me.role==="ROLE_EMPLOYEE";
 const path="/resources/projects/"+project.id;
 const [data,D]=useState(null),[tasks,T]=useState([]),[loading,L]=useState(true),[error,E]=useState(""),[tab,S]=useState("Overview"),[modal,M]=useState(null),[search,SQ]=useState(""),[hours,H]=useState("40"),[suggestions,C]=useState(null),[finding,F]=useState(false),[suggestedHours,SH]=useState("40");
 async function refresh(){L(true);E("");try{const [d,t]=await Promise.all([api(path),api("/projects/"+project.id+"/tasks")]);D(d);T(t)}catch(ex){E(ex.message)}finally{L(false)}}
 useEffect(()=>{refresh()},[path]);
 async function mutate(suffix,method,body){await api(path+suffix,method,body);await refresh()}
 async function find(e){e.preventDefault();F(true);E("");try{C(await api(path+"/suggestions?skill="+encodeURIComponent(search)+"&hours="+encodeURIComponent(hours)));SH(hours)}catch(ex){E(ex.message)}finally{F(false)}}
 const done=tasks.filter(t=>t.status==="DONE").length,progress=tasks.length?Math.round(100*done/tasks.length):0;
 const utilization=data?.allocated?Math.round(data.approved/data.allocated*100):0;
 function exportReport(){csvDownload("project-"+project.id+"-report.csv",[
  ["Project",project.name],["Task scope",employee?"Assigned tasks":"All project tasks"],["Completed tasks",done],["Total tasks",tasks.length],
  ["Currency","INR"],["Budget",data.allocated],["Approved expenses",data.approved],["Remaining",data.remaining],["Pending",data.pending],["Estimate",data.estimated],
  [],["Expense","Employee ID","Category","Amount","Status","Review note"],...data.expenses.map(x=>[x.title,x.employeeId,x.category,x.amount,x.status,x.reviewNote]),
  [],["Task","Assignee","Priority","Status","Due date"],...tasks.map(t=>[t.title,t.assigneeId,t.priority,t.status,t.dueDate]),
  [],["Estimate","Category","Employee ID","Quantity","Unit rate"],...data.estimates.map(l=>[l.title,l.category,l.employeeId,l.quantity,l.unitRate])]);}
 return <>
  <div className="rowline mb-3"><button onClick={close}><ArrowLeft size={17}/> Back to projects</button><button onClick={refresh} disabled={loading}><RefreshCw size={16}/> Refresh</button></div>
  <div className="rowline mb-4"><div><small>PROJECT #{project.id} / RESOURCES</small><h2 className="mt-2">{project.name}</h2></div>{data&&<button className="btn btn-outline-primary" onClick={exportReport}><Download size={17}/> Export CSV</button>}</div>
  <nav className="worktabs resource-tabs mb-4" aria-label="Resource sections">{["Overview",...(!employee?["Estimates"]:[]),...(manager?["Suggestions"]:[]),"Expenses"].map(t=><button key={t} aria-pressed={tab===t} onClick={()=>S(t)}>{t}</button>)}</nav>
  {error&&<div className="alert alert-danger" role="alert">{error}</div>}
  {loading&&!data&&<p role="status">Loading resources…</p>}
  {data&&<>
   {tab==="Overview"&&<>
    <div className="resource-metrics">
     <Metric label="Allocated budget" value={money(data.allocated)} detail={data.configured?"Project budget":"Not configured"}/>
     <Metric label="Approved expenditure" value={money(data.approved)} detail="Actual recorded cost"/>
     <Metric label="Remaining budget" value={money(data.remaining)} detail="Approved expenses only"/>
     <Metric label="Pending requests" value={money(data.pending)} detail="Not deducted yet"/>
    </div>
    <div className="resource-grid mt-3">
     <section className="panel"><div className="rowline"><h3>Budget utilization</h3>{manager&&<button onClick={()=>M({kind:"budget"})}>{data.configured?"Edit budget":"Allocate budget"}</button>}</div>
      <div className="meter mt-4"><div style={{width:Math.min(100,utilization)+"%"}}/></div><p className="mt-2">{utilization}% used · {money(data.remaining)} available</p>
      {!employee&&<><hr/><div className="rowline"><span>Estimated cost</span><strong>{money(data.estimated)}</strong></div><div className="rowline mt-2"><span>Estimate − actual</span><strong>{money(data.estimated-data.approved)}</strong></div></>}
     </section>
     <section className="panel"><h3>{employee?"My task progress":"Project task progress"}</h3><div className="meter mt-4"><div style={{width:progress+"%"}}/></div><p className="mt-2">{done} of {tasks.length} completed ({progress}%)</p>
      {["TODO","IN_PROGRESS","IN_REVIEW","DONE"].map(v=><div className="rowline mt-2" key={v}><span>{words(v)}</span><strong>{tasks.filter(t=>t.status===v).length}</strong></div>)}
     </section>
    </div>
   </>}
   {tab==="Estimates"&&<section className="panel">
    <div className="rowline"><div><h3>Cost estimate</h3><p className="text-secondary mb-0">Planned labor and non-labor costs</p></div>{manager&&<button className="btn btn-primary" onClick={()=>M({kind:"estimate"})}><Plus size={17}/> Add estimate</button>}</div>
    <div className="rowline my-3"><strong>Total estimated cost</strong><strong>{money(data.estimated)}</strong></div>
    <div className="table-responsive"><table className="table align-middle"><thead><tr><th>Item</th><th>Category</th><th>Qty / hours</th><th>Rate</th><th>Cost</th>{manager&&<th>Action</th>}</tr></thead><tbody>
     {data.estimates.map(l=><tr key={l.id}><td>{l.title}{l.employeeId&&<small className="d-block">Employee #{l.employeeId}</small>}</td><td>{words(l.category)}</td><td>{l.quantity}</td><td>{money(l.unitRate)}</td><td>{money(l.quantity*l.unitRate)}</td>{manager&&<td><button aria-label={"Remove "+l.title} onClick={()=>M({kind:"delete",line:l})}><Trash2 size={16}/></button></td>}</tr>)}
    </tbody></table></div>{!data.estimates.length&&<p className="text-secondary">No estimate lines yet.</p>}
   </section>}
   {tab==="Suggestions"&&manager&&<section className="panel"><h3>Resource suggestions</h3><p className="text-secondary">Find active employees by skill, nominal weekly capacity and estimated labor cost. Current workload is not tracked.</p>
    <form onSubmit={find} className="resource-search"><div><label htmlFor="skill-query">Skill (optional)</label><input id="skill-query" className="form-control" value={search} onChange={e=>SQ(e.target.value)} placeholder="e.g. Java"/></div><div><label htmlFor="planned-hours">Estimated hours</label><input id="planned-hours" className="form-control" type="number" min=".01" max="10000" step=".01" required value={hours} onChange={e=>H(e.target.value)}/></div><button className="btn btn-primary" disabled={finding}><Search size={16}/> {finding?"Searching…":"Find employees"}</button></form>
    {suggestions&&<div className="resource-grid mt-4">{suggestions.map(c=><article key={c.id} className="candidate"><div className="rowline"><strong className="text-break">{c.email}</strong><span className="pill">#{c.id}</span></div><p className="mt-2">{c.skills.map(s=>s.name+" "+s.level+"/5").join(" · ")||"No skills recorded"}</p><div className="rowline"><span>{money(c.hourlyRate)}/hr</span><strong>{money(c.estimatedCost)}</strong></div><p className="mt-2">{c.weeklyCapacityHours} hr/week · {c.withinWeeklyCapacity?"Within one week’s capacity":"Exceeds one week’s capacity"}</p><div className="d-flex gap-2 flex-wrap"><button className="btn btn-outline-primary" onClick={()=>M({kind:"candidate",candidate:c,hours:suggestedHours})}>Add labor estimate</button><button className="btn btn-outline-secondary" onClick={()=>M({kind:"member",candidate:c})}>Add to team</button></div></article>)}
    {!suggestions.length&&<p>No matching employee profiles. Ask admin to configure skills and rates.</p>}</div>}
   </section>}
   {tab==="Expenses"&&<section className="panel"><div className="rowline"><div><h3>{employee?"My expense requests":"Expense requests"}</h3><p className="text-secondary mb-0">Only approved expenses reduce the budget.</p></div>{employee&&<button className="btn btn-primary" disabled={!data.configured} onClick={()=>M({kind:"expense"})}><Plus size={17}/> New expense</button>}</div>
    {!data.configured&&<p className="alert alert-info mt-3">The project manager must allocate a budget before employees can submit expenses.</p>}
    {data.expenses.map(x=><article className="expense-item" key={x.id}><div className="rowline"><div><h4>{x.title}</h4><small>Employee #{x.employeeId} · {words(x.category)}</small></div><strong>{money(x.amount)}</strong></div><p className="mt-3 text-break">{x.justification}</p><div className="rowline"><span className={"pill "+(x.status==="APPROVED"?"green":x.status==="REJECTED"?"expense-rejected":"")}>{words(x.status)}</span><small>{new Date(x.submittedAt).toLocaleString()}</small></div>{x.reviewNote&&<p className="mt-2 text-break"><strong>Review:</strong> {x.reviewNote}</p>}
    {manager&&x.status==="PENDING"&&<div className="d-flex gap-2 mt-3"><button className="btn btn-primary" onClick={()=>M({kind:"review",expense:x,status:"APPROVED"})}>Approve expense</button><button className="btn btn-outline-danger" onClick={()=>M({kind:"review",expense:x,status:"REJECTED"})}>Reject expense</button></div>}</article>)}
    {!data.expenses.length&&<p className="text-secondary mt-3">No expense requests yet.</p>}
   </section>}
  </>}
  {modal?.kind==="budget"&&<FormDialog Dialog={Dialog} title="Allocate project budget" action="Save budget" close={()=>M(null)} save={v=>mutate("/budget","PUT",{amount:v.amount})}><label htmlFor="budget-amount">Total budget (INR)</label><input id="budget-amount" className="form-control" name="amount" type="number" min=".01" max="999999999999.99" step=".01" defaultValue={data.allocated||""} required/><p>Cannot be lower than already approved costs.</p></FormDialog>}
  {["estimate","candidate"].includes(modal?.kind)&&<FormDialog Dialog={Dialog} title="Add cost estimate" action="Save estimate" close={()=>M(null)} save={v=>mutate("/estimates","POST",{title:v.title,category:modal.candidate?"LABOR":v.category,quantity:v.quantity,unitRate:modal.candidate?null:v.unitRate,employeeId:modal.candidate?.id||null})}>
   <label htmlFor="estimate-title">Item name</label><input id="estimate-title" className="form-control" name="title" defaultValue={modal.candidate?"Labor · "+modal.candidate.email:""} maxLength={160} required/>
   {!modal.candidate&&<><label>Category</label><Category/></>}<label htmlFor="estimate-qty">Quantity / hours</label><input id="estimate-qty" className="form-control" name="quantity" type="number" step=".01" min=".01" max="999999.99" defaultValue={modal.hours||"1"} required/>
   {modal.candidate?<p>Rate from employee profile: {money(modal.candidate.hourlyRate)}/hour (saved at submission).</p>:<><label htmlFor="estimate-rate">Unit rate (INR)</label><input id="estimate-rate" className="form-control" name="unitRate" type="number" step=".01" min=".01" max="99999999.99" required/></>}
  </FormDialog>}
  {modal?.kind==="delete"&&<FormDialog Dialog={Dialog} title="Remove estimate" action="Remove estimate" close={()=>M(null)} save={()=>mutate("/estimates/"+modal.line.id,"DELETE")}><p>Remove {modal.line.title} from the estimate?</p></FormDialog>}
  {modal?.kind==="member"&&<FormDialog Dialog={Dialog} title="Add employee to project" action="Confirm member" close={()=>M(null)} save={()=>api("/projects/"+project.id+"/members/"+modal.candidate.id,"PUT")}><p>Add {modal.candidate.email} (#{modal.candidate.id}) to {project.name}?</p></FormDialog>}
  {modal?.kind==="expense"&&<FormDialog Dialog={Dialog} title="New expense request" action="Submit expense" close={()=>M(null)} save={v=>mutate("/expenses","POST",v)}>
   <label htmlFor="expense-title">Expense title</label><input id="expense-title" className="form-control" name="title" maxLength={160} required/><label>Category</label><Category/>
   <label htmlFor="expense-amount">Amount (INR)</label><input id="expense-amount" className="form-control" name="amount" type="number" step=".01" min=".01" max="999999999999.99" required/>
   <label htmlFor="expense-note">Justification / receipt reference</label><textarea id="expense-note" className="form-control" name="justification" rows={4} maxLength={2000} required/>
  </FormDialog>}
  {modal?.kind==="review"&&<FormDialog Dialog={Dialog} title={modal.status==="APPROVED"?"Approve expense":"Reject expense"} action={modal.status==="APPROVED"?"Confirm approval":"Confirm rejection"} close={()=>M(null)} save={v=>mutate("/expenses/"+modal.expense.id,"PATCH",{status:modal.status,note:v.note})}><p>{modal.expense.title} · {money(modal.expense.amount)}</p><label htmlFor="review-note">Review note {modal.status==="REJECTED"?"(required)":"(optional)"}</label><textarea id="review-note" className="form-control" name="note" required={modal.status==="REJECTED"} maxLength={2000}/></FormDialog>}
 </>
}
