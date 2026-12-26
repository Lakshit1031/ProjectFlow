import React,{useEffect,useState} from "react";
import {Bell,RefreshCw} from "lucide-react";
import {api} from "./api";
export default function Activity({me}){
 const [items,I]=useState([]),[busy,B]=useState(true),[error,E]=useState("");
 async function load(){B(true);E("");try{
  const projects=await api("/projects");
  const results=await Promise.allSettled(projects.map(async p=>{
    const [tasks,resources]=await Promise.all([api("/projects/"+p.id+"/tasks"),api("/resources/projects/"+p.id)]);
    const manager=me.role==="ROLE_MANAGER",employee=me.role==="ROLE_EMPLOYEE";
    return [...tasks.filter(t=>manager?t.status==="IN_REVIEW":employee?t.status!=="IN_PROGRESS"||t.reviewNote:false).map(t=>({key:"t"+t.id,project:p.name,title:t.title,detail:manager?"Task awaiting review":t.status==="DONE"?"Task approved":t.status==="TODO"?"New assigned task":t.status==="IN_REVIEW"?"Task submitted":t.reviewNote,kind:"Task"})),
    ...resources.expenses.filter(x=>manager?x.status==="PENDING":employee?x.status!=="PENDING":false).map(x=>({key:"e"+x.id,project:p.name,title:x.title,detail:x.status==="PENDING"?"Expense awaiting review":x.status.toLowerCase()+" · "+(x.reviewNote||""),kind:"Expense"}))];
  }));
  I(results.flatMap(r=>r.status==="fulfilled"?r.value:[]));if(results.some(r=>r.status==="rejected"))E("Some projects could not be loaded. Refresh to retry.");
 }catch(e){E(e.message)}finally{B(false)}}
 useEffect(()=>{load()},[]);
 return <><div className="rowline mb-4"><div><h2>Notifications</h2><p className="text-secondary">Current task assignments, reviews and expense decisions</p></div><button onClick={load} disabled={busy}><RefreshCw size={16}/> Refresh</button></div>{error&&<div className="alert alert-warning">{error}</div>}{busy?<p>Loading notifications…</p>:items.length?<section className="panel">{items.map(x=><article className="expense-item" key={x.project+x.key}><div className="rowline"><span className="pill">{x.kind}</span><small>{x.project}</small></div><h4 className="mt-2">{x.title}</h4><p>{x.detail}</p></article>)}</section>:<div className="panel text-center py-5"><Bell size={32}/><h3 className="mt-3">You're all caught up</h3><p>No current actions or updates.</p></div>}</>
}
