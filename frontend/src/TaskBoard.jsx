import React, {useEffect,useState} from "react";
import {ArrowLeft, CalendarDays, Plus, RefreshCw, UserRound} from "lucide-react";
import {api} from "./api";

const columns = [
  ["TODO", "To do"],
  ["IN_PROGRESS", "In progress"],
  ["IN_REVIEW", "In review"],
  ["DONE", "Done"],
];
const priorities = ["LOW","MEDIUM","HIGH","CRITICAL"];
const date = value => new Date(value + "T00:00:00").toLocaleDateString("en-GB",
  {day:"numeric",month:"short",year:"numeric"});
const employeeAction = {TODO:"Start task", IN_PROGRESS:"Submit for review"};

function NewTask({project, members, create, Dialog, close}) {
  const [error,setError] = useState("");
  const [busy,setBusy] = useState(false);
  async function submit(e) {
    e.preventDefault();
    const fields = Object.fromEntries(new FormData(e.currentTarget));
    if (!fields.title.trim()) return setError("Enter a task title.");
    setBusy(true);
    setError("");
    try {
      await create({...fields,title:fields.title.trim(),assigneeId:Number(fields.assigneeId)});
    } catch(e) { setError(e.message); setBusy(false); }
  }
  return <Dialog title="New task" close={()=>!busy&&close()}>
    <form onSubmit={submit}>
      <label htmlFor="task-title">Task title</label>
      <input id="task-title" name="title" className="form-control" required maxLength={150}/>
      <label htmlFor="task-description">Description</label>
      <textarea id="task-description" name="description" className="form-control" rows={3} maxLength={2000}/>
      <label htmlFor="assignee">Assign to</label>
      <select id="assignee" name="assigneeId" className="form-select" required defaultValue="">
        <option value="" disabled>Select a project member</option>
        {members.map(id=><option key={id} value={id}>Employee #{id}</option>)}
      </select>
      <label htmlFor="priority">Priority</label>
      <select id="priority" name="priority" className="form-select" defaultValue="MEDIUM">
        {priorities.map(p=><option value={p} key={p}>{p[0]+p.slice(1).toLowerCase()}</option>)}
      </select>
      <label htmlFor="due">Due date</label>
      <input id="due" type="date" name="dueDate" min={project.startDate} max={project.endDate} required className="form-control"/>
      {!members.length && <p className="text-secondary">Add an employee in Manage members before creating tasks.</p>}
      {error && <p className="text-danger" role="alert">{error}</p>}
      <button className="btn btn-primary w-100 mt-4" disabled={busy||!members.length}>{busy?"Creating…":"Create task"}</button>
    </form>
  </Dialog>;
}

function ChangeStatus({action,save,Dialog,close}) {
  const [note,setNote] = useState("");
  const [error,setError] = useState("");
  const [busy,setBusy] = useState(false);
  const rejection = action.label==="Request changes";
  const approval = action.label==="Approve";
  async function submit(e){
    e.preventDefault();
    if (!approval && !note.trim()) return setError("Enter a note.");
    setBusy(true);
    setError("");
    try {await save(note);}
    catch(e){setError(e.message);setBusy(false);}
  }
  return <Dialog title={action.label} close={()=>!busy&&close()}>
    <p>{action.task.title}</p>
    <form onSubmit={submit}>
      <label htmlFor="task-note">{approval?"Review note (optional)":rejection?"Reason for requesting changes":"Work summary or evidence link"}</label>
      <textarea id="task-note" className="form-control" rows={5} value={note} maxLength={2000} required={!approval} onChange={e=>setNote(e.target.value)}/>
      {error && <p role="alert" className="text-danger">{error}</p>}
      <button disabled={busy} className="btn btn-primary mt-4 w-100">{busy?"Saving…":action.label}</button>
    </form>
  </Dialog>;
}

export default function TaskBoard({project,me,Dialog,close}) {
  const manager = me.role==="ROLE_MANAGER" && project.managerId===me.id;
  const employee = me.role==="ROLE_EMPLOYEE";
  const [tasks,setTasks] = useState([]);
  const [members,setMembers] = useState([]);
  const [loading,setLoading] = useState(true);
  const [working,setWorking] = useState(false);
  const [modal,setModal] = useState(null);
  const [error,setError] = useState("");
  const [notice,setNotice] = useState("");
  const base = "/projects/"+project.id;
  async function refresh(){
    setLoading(true);
    setError("");
    setNotice("");
    try {
      const [data,team] = await Promise.all([api(base+"/tasks"),manager?api(base+"/members"):[]]);
      setTasks(data);
      setMembers(team);
    } catch(e){setError(e.message);}
    finally {setLoading(false);}
  }
  useEffect(()=>{refresh();},[project.id]);
  async function create(body){
    const task = await api(base+"/tasks","POST",body);
    setTasks(old=>[task,...old]);
    setModal(null);
    setNotice("Task created.");
  }
  async function change(action,note){
    const updated = await api(base+"/tasks/"+action.task.id+"/status","PATCH",{
      status:action.status,version:action.task.version,note
    });
    setTasks(old=>old.map(t=>t.id===updated.id?updated:t));
    setModal(null);
    setNotice(action.status==="DONE"?"Task approved and completed.":action.status==="IN_REVIEW"?"Submitted to your manager.":action.label==="Request changes"?"Task returned to employee.":"Task started.");
  }
  async function start(task){
    setWorking(true);
    setError("");
    setNotice("");
    try {await change({task,status:"IN_PROGRESS",label:"Start task"},"");}
    catch(e){setError(e.message);}
    finally{setWorking(false);}
  }
  return <>
    <button className="mb-3" onClick={close}><ArrowLeft size={17}/> Back to projects</button>
    <div className="rowline mb-4">
      <div><h2 className="mb-1">{project.name}</h2><p className="text-secondary mb-0">{employee?"My assigned tasks":"Project tasks"} · {tasks.filter(t=>t.status==="DONE").length} of {tasks.length} completed</p></div>
      <div className="d-flex align-items-center gap-3">
        <button disabled={loading||working} onClick={refresh}><RefreshCw size={16}/> Refresh</button>
        {manager && <button className="btn btn-primary" disabled={loading||working||!!modal} onClick={()=>setModal("new")}><Plus size={18}/> New task</button>}
      </div>
    </div>
    {error && <div className="alert alert-danger" role="alert">{error} <button onClick={refresh}>Reload board</button></div>}
    {notice && <div className="alert alert-success" role="status">{notice}</div>}
    {loading ? <p role="status">Loading tasks…</p> :
      <div className="task-grid">
        {columns.map(([key,label])=>{
          const cards=tasks.filter(t=>t.status===key);
          return <section className="task-column" key={key} aria-label={label}>
            <div className="task-column-head"><span className={"task-dot "+key.toLowerCase()}/><h3>{label}</h3><span className="task-count">{cards.length}</span></div>
            {!cards.length&&<p className="task-empty">No tasks</p>}
            {cards.map(t=><article className="task-card" key={t.id}>
              <div className="rowline"><small>#{t.id}</small><span className={"priority "+t.priority.toLowerCase()}>{t.priority.toLowerCase()}</span></div>
              <h4>{t.title}</h4>
              {t.description&&<p className="task-description">{t.description}</p>}
              <div className="task-meta"><span><UserRound size={14}/> Employee #{t.assigneeId}</span><span><CalendarDays size={14}/> {date(t.dueDate)}</span></div>
              {t.submissionNote&&<div className="task-note"><strong>Work submitted</strong><p>{t.submissionNote}</p></div>}
              {t.reviewedBy&&<div className="task-note"><strong>{t.status==="DONE"?"Approved":"Changes requested"} by #{t.reviewedBy}</strong>{t.reviewNote&&<p>{t.reviewNote}</p>}</div>}
              {employee&&t.assigneeId===me.id&&employeeAction[t.status]&&<button className="task-action" disabled={working} onClick={()=>t.status==="TODO"?start(t):setModal({task:t,status:"IN_REVIEW",label:"Submit for review"})}>{employeeAction[t.status]}</button>}
              {manager&&t.status==="IN_REVIEW"&&<div className="task-review-actions">
                <button className="task-action approve" onClick={()=>setModal({task:t,status:"DONE",label:"Approve"})}>Approve</button>
                <button className="task-action reject" onClick={()=>setModal({task:t,status:"IN_PROGRESS",label:"Request changes"})}>Request changes</button>
              </div>}
            </article>)}
          </section>
        })}
      </div>}
    {modal==="new"?<NewTask Dialog={Dialog} project={project} members={members} create={create} close={()=>setModal(null)}/>:
      modal&&<ChangeStatus Dialog={Dialog} action={modal} close={()=>setModal(null)} save={note=>change(modal,note)}/>}
  </>;
}
