import React, { useState, useEffect } from "react";
import { CalendarDays, FolderKanban, Plus, RefreshCw, Search, Users } from "lucide-react";
import {api} from "./api";
import TaskBoard from "./TaskBoard";
import Resources from "./Resources";

const date = value => new Date(value + "T00:00:00").toLocaleDateString("en-GB",
  {day:"numeric",month:"short",year:"numeric"});
const status = value => value.toLowerCase().replaceAll("_"," ");
const message = e => e.status === 400 ? "Check the dates and choose an active manager." : e.message;

function CreateProject({me, managers, done, close, Dialog}) {
  const [busy,setBusy] = useState(false);
  const [error,setError] = useState("");
  const [start,setStart] = useState("");
  const admin = me.role === "ROLE_ADMIN";
  async function submit(event) {
    event.preventDefault();
    const fields = Object.fromEntries(new FormData(event.currentTarget));
    if (!fields.name.trim()) return setError("Enter a project name.");
    if (fields.endDate < fields.startDate) return setError("Choose an end date on or after the start date.");
    setBusy(true);
    setError("");
    try {
      done(await api("/projects","POST",{...fields,name:fields.name.trim(),
        description:fields.description.trim(), managerId:admin ? Number(fields.managerId) : me.id}));
    } catch (e) { setError(message(e)); setBusy(false); }
  }
  return <Dialog title="New project" close={() => !busy && close()}>
    <form onSubmit={submit}>
      <label htmlFor="project-name">Project name</label>
      <input className="form-control" id="project-name" name="name" required maxLength={150}/>
      <label htmlFor="description">Description (optional)</label>
      <textarea className="form-control" id="description" name="description" rows={3} maxLength={2000}/>
      {admin ? <>
        <label htmlFor="manager">Project manager</label>
        <select id="manager" className="form-select" name="managerId" required defaultValue="">
          <option value="" disabled>Select a manager</option>
          {managers.map(u => <option key={u.id} value={u.id}>{u.email} · #{u.id}</option>)}
        </select>
        {!managers.length && <p>Promote an active employee in People → Users first.</p>}
      </> : <p>Managed by you · {me.email}</p>}
      <div className="row gx-2">
        <div className="col-sm-6"><label htmlFor="start">Start date</label>
          <input id="start" className="form-control" name="startDate" type="date" required onChange={e=>setStart(e.target.value)}/></div>
        <div className="col-sm-6"><label htmlFor="end">End date</label>
          <input id="end" className="form-control" name="endDate" type="date" min={start} required/></div>
      </div>
      {error && <p role="alert" className="text-danger">{error}</p>}
      <button className="btn btn-primary w-100 mt-4" disabled={busy || (admin && !managers.length)}>{busy ? "Creating…" : "Create project"}</button>
    </form>
  </Dialog>;
}

function Members({project,canAdd,users,Dialog,close}) {
  const path = "/projects/" + project.id + "/members";
  const [ids,setIds] = useState(null);
  const [error,setError] = useState("");
  const [busy,setBusy] = useState(false);
  const [note,setNote] = useState("");
  async function load() {
    setBusy(true);
    setError("");
    try { setIds(await api(path)); }
    catch(e) { setError(e.message); }
    finally { setBusy(false); }
  }
  useEffect(()=>{load();},[path]);
  async function add(event) {
    event.preventDefault();
    const form = event.currentTarget;
    const id = Number(form.elements.employee.value);
    setNote("");
    setError("");
    if (!Number.isSafeInteger(id) || id<1) return setError("Enter a valid employee ID.");
    if (ids.includes(id)) return setError("This employee is already on the team.");
    setBusy(true);
    try {
      await api(path+"/"+id,"PUT");
      setIds(old=>[...old,id]);
      setNote("Employee #"+id+" added.");
      form.reset();
    } catch(e) {
      setError(e.status===400 ? "Check that the ID belongs to an active employee." : e.message);
    } finally { setBusy(false); }
  }
  return <Dialog title="Project members" close={()=>!busy && close()}>
    <p>{project.name}</p>
    {ids && <>
      {ids.length ? <ul className="list-group mb-2">{ids.map(id=>
        <li className="list-group-item text-break" key={id}>{users.find(u=>u.id===id)?.email || "Employee"} · #{id}</li>)}</ul>
        : <p className="text-secondary">No members yet.</p>}
      {canAdd && <form onSubmit={add}>
        <label htmlFor="employee">Employee ID</label>
        <div className="d-flex gap-2">
          <input id="employee" name="employee" className="form-control" type="number" min="1" required/>
          <button disabled={busy} className="btn btn-primary text-nowrap">Add member</button>
        </div>
        <p className="text-secondary">Ask the employee for their ID from My account.</p>
      </form>}
    </>}
    {busy && <p role="status">Updating team…</p>}
    {note && <p role="status" className="text-success">{note}</p>}
    {error && <p role="alert" className="text-danger">{error} <button onClick={load}>Reload team</button></p>}
  </Dialog>;
}

export default function Projects({me,Dialog}) {
  const admin = me.role === "ROLE_ADMIN";
  const manager = me.role === "ROLE_MANAGER";
  const [projects,setProjects] = useState([]);
  const [users,setUsers] = useState([]);
  const [modal,setModal] = useState(null);
  const [board,setBoard] = useState(null);
  const [resource,setResource] = useState(null);
  const [statusProject,setStatusProject] = useState(null);
  const [statusError,setStatusError] = useState("");
  const [statusBusy,setStatusBusy] = useState(false);
  const [busy,setBusy] = useState(true);
  const [error,setError] = useState("");
  const [query,setQuery] = useState("");
  const [filter,setFilter] = useState("");
  const [notice,setNotice] = useState("");
  async function refresh(){
    setBusy(true);
    setError("");
    setNotice("");
    try {
      const [rows,directory] = await Promise.all([api("/projects"),admin ? api("/users") : []]);
      setProjects(rows);
      setUsers(directory);
    } catch(e){setError(e.message);}
    finally {setBusy(false);}
  }
  useEffect(()=>{refresh();},[]);
  const visible = projects.filter(p=>(!filter || p.status===filter) &&
    p.name.toLowerCase().includes(query.trim().toLowerCase()));
  const close = ()=>setModal(null);
  if (resource) return <Resources key={resource.id} project={resource} me={me} Dialog={Dialog} close={()=>setResource(null)}/>;
  if (board) return <TaskBoard key={board.id} project={board} me={me} Dialog={Dialog} close={()=>setBoard(null)}/>;
  return <>
    <div className="rowline mb-4">
      <div><small>PROJECTFLOW / {admin?"ADMIN":manager?"MANAGER":"EMPLOYEE"}</small>
        <h2 className="mt-2 mb-0">{manager?"Manager dashboard":admin?"All projects":"Assigned projects"}</h2></div>
      {(manager||admin) && <button className="btn btn-primary" disabled={busy||!!error} onClick={()=>setModal("new")}><Plus size={18}/> New project</button>}
    </div>
    {error ? <div className="alert alert-danger" role="alert">{error} <button onClick={refresh}>Retry</button></div> :
    busy ? <p role="status">Loading projects…</p> : <>
      {notice && <div role="status" className="alert alert-success">{notice}</div>}
      <div className="row g-3 mb-4">
        {[["","All projects"],["PLANNED","Planned"],["IN_PROGRESS","In progress"],["COMPLETED","Completed"]].map(([key,label])=>
          <div className="col-6 col-lg-3" key={key}>
            <button className={"tile "+(filter===key?"selected":"")} aria-pressed={filter===key} onClick={()=>setFilter(key)}>
              {label}<strong>{projects.filter(p=>!key||p.status===key).length}</strong>
            </button>
          </div>)}
      </div>
      <div className="rowline mb-3">
        <div className="field bg-white"><Search/><input placeholder="Search projects" aria-label="Search projects" value={query} onChange={e=>setQuery(e.target.value)}/></div>
        <button onClick={refresh}><RefreshCw size={16}/> Refresh</button>
      </div>
      {!visible.length && <div className="panel text-center py-5"><FolderKanban size={38} color="var(--violet)"/>
        <h3 className="mt-3">{projects.length?"No matching projects":"No projects yet"}</h3>
        {projects.length ? <button onClick={()=>{setFilter("");setQuery("");}}>Clear filters</button> :
          manager||admin ? "Choose New project to get started." : "Projects will appear here when your manager adds you."}
      </div>}
      <div className="row g-3">{visible.map(p=><div className="col-md-6 col-xl-4" key={p.id}>
        <article className="panel projectcard">
          <div className="rowline"><small>PROJECT #{p.id}</small><span className={"pill "+(p.status==="COMPLETED"?"green":"")}>{status(p.status)}</span></div>
          <h3 className="mt-4">{p.name}</h3>
          {p.description && <p className="text-secondary">{p.description}</p>}
          <div className="mt-auto pt-3"><CalendarDays size={16}/> {date(p.startDate)} – {date(p.endDate)}</div>
          <div className="mt-2">Manager · {manager?"You":users.find(u=>u.id===p.managerId)?.email || "#"+p.managerId}</div>
          <button className="mt-3 pt-3 border-top text-start" onClick={()=>setBoard(p)}><FolderKanban size={17}/> Task board</button>
          <button className="mt-3 text-start" onClick={()=>setResource(p)}>₹ Resources &amp; budget</button>
          {manager && <button className="mt-3 text-start" onClick={()=>{setStatusError("");setStatusProject(p)}}>Change project status</button>}
          {(manager||admin) && <button className="mt-3 text-start" onClick={()=>setModal(p)}><Users size={17}/> {manager?"Manage members":"View members"}</button>}
        </article>
      </div>)}</div>
    </>}
    {statusProject && <Dialog title="Change project status" close={()=>!statusBusy&&setStatusProject(null)}>
      <form onSubmit={async e=>{e.preventDefault();const value=new FormData(e.currentTarget).get("status");setStatusBusy(true);setStatusError("");try{const updated=await api("/projects/"+statusProject.id+"/status","PATCH",{status:value});setProjects(old=>old.map(p=>p.id===updated.id?updated:p));setStatusProject(null)}catch(ex){setStatusError(ex.message)}finally{setStatusBusy(false)}}}>
        <p>{statusProject.name}</p><label htmlFor="project-status">Status</label><select id="project-status" name="status" className="form-select" defaultValue={statusProject.status}>{["PLANNED","IN_PROGRESS","ON_HOLD","COMPLETED","CANCELLED"].map(v=><option key={v} value={v}>{status(v)}</option>)}</select>
        <p>Completion requires every task to be approved. Reopen a closed project to add tasks.</p>{statusError&&<p role="alert" className="text-danger">{statusError}</p>}<button className="btn btn-primary w-100 mt-3" disabled={statusBusy}>Save project status</button>
      </form></Dialog>}
    {modal==="new" ? <CreateProject me={me} Dialog={Dialog} close={close} managers={users.filter(u=>u.enabled&&u.role==="ROLE_MANAGER")}
      done={p=>{setProjects(old=>[p,...old]);setQuery("");setFilter("");setNotice("Project created.");close();}}/> :
      modal && <Members Dialog={Dialog} close={close} project={modal} canAdd={manager && modal.managerId===me.id} users={users}/>}
  </>;
}
