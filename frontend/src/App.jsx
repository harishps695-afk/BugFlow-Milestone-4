import React, { useEffect, useMemo, useState } from 'react'
import { Activity, AlertCircle, BarChart3, Bug, CheckCircle2, CirclePlus, ClipboardList, LogOut, MessageSquare, RefreshCw, ShieldCheck, Sparkles, Users } from 'lucide-react'
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts'
import api from './api'

const demoEmail = 'admin@bugflow.dev'
const initialLogin = { email: demoEmail, password: 'BugFlow@123' }

export default function App() {
  const [user,setUser] = useState(() => { try { return JSON.parse(localStorage.getItem('bugflow_user')) } catch { return null } })
  const [login,setLogin] = useState(initialLogin)
  const [error,setError] = useState('')
  const [issues,setIssues] = useState([])
  const [summary,setSummary] = useState(null)
  const [monthly,setMonthly] = useState([])
  const [sprints,setSprints] = useState([])
  const [tab,setTab] = useState('overview')
  const [busy,setBusy] = useState(false)
  const [form,setForm] = useState({title:'',description:'',priority:'MEDIUM',severity:'MEDIUM',assigneeEmail:'developer@bugflow.dev'})
  const [sprintName,setSprintName] = useState('')
  const [comment,setComment] = useState({})
  const [selected,setSelected] = useState(null)
  const [prediction,setPrediction] = useState(null)

  async function signIn(e) {
    e.preventDefault(); setError(''); setBusy(true)
    try {
      const {data} = await api.post('/auth/login',login)
      localStorage.setItem('bugflow_token',data.token); localStorage.setItem('bugflow_user',JSON.stringify(data.user)); setUser(data.user)
    } catch { setError('Login failed. Check your email and password.') } finally { setBusy(false) }
  }
  function signOut(){localStorage.removeItem('bugflow_token');localStorage.removeItem('bugflow_user');setUser(null);setIssues([])}
  async function load() {
    setBusy(true)
    try {
      const [i,s,m,sp] = await Promise.all([api.get('/issues'),api.get('/reports/summary'),api.get('/reports/monthly'),api.get('/sprints')])
      setIssues(i.data);setSummary(s.data);setMonthly(m.data);setSprints(sp.data)
    } catch(e) { if(e.response?.status===401) signOut(); else setError('Could not load data. Check that the backend is running.') } finally { setBusy(false) }
  }
  useEffect(()=>{if(user)load()},[user])
  async function createIssue(e){e.preventDefault();try{await api.post('/issues',form);setForm({title:'',description:'',priority:'MEDIUM',severity:'MEDIUM',assigneeEmail:'developer@bugflow.dev'});setTab('issues');load()}catch{setError('Unable to create issue. Check required fields.')}}
  async function updateIssue(id,patch){try{await api.patch(`/issues/${id}`,patch);load()}catch{setError('Issue update failed.')}}
  async function addComment(id){if(!comment[id]?.trim())return;try{await api.post(`/issues/${id}/comments`,{message:comment[id]});setComment({...comment,[id]:''});setSelected(null);load()}catch{setError('Could not add comment.')}}
  async function predict(){try{const {data}=await api.post('/predictions/severity',{title:form.title,description:form.description});setPrediction(data);setForm(f=>({...f,severity:data.severity}))}catch{setError('ML service unavailable. Start the Python service first.')}}
  async function createSprint(e){e.preventDefault();if(!sprintName.trim())return;try{await api.post('/sprints',{name:sprintName});setSprintName('');load()}catch{setError('Could not create sprint.')}}
  const roleLabel = user?.role?.replaceAll('_',' ')
  if(!user) return <div className="login-shell"><div className="login-card"><div className="brand"><div className="brand-icon"><Bug/></div><div><b>BugFlow</b><small>DEFECT INTELLIGENCE PLATFORM</small></div></div><div className="login-copy"><span className="eyebrow">WELCOME BACK</span><h1>Ship better software.<br/><em>Fix bugs faster.</em></h1><p>One workspace for defect tracking, sprint delivery and engineering insights.</p></div><form onSubmit={signIn} className="login-form"><label>Email address<input type="email" value={login.email} onChange={e=>setLogin({...login,email:e.target.value})} required/></label><label>Password<input type="password" value={login.password} onChange={e=>setLogin({...login,password:e.target.value})} required/></label>{error&&<div className="error">{error}</div>}<button className="primary full" disabled={busy}>{busy?'Signing in…':'Sign in to BugFlow'}</button></form><div className="demo-note"><ShieldCheck size={16}/> Demo: admin@bugflow.dev / BugFlow@123</div></div></div>

  return <div className="app-shell">
    <aside className="sidebar"><div className="brand"><div className="brand-icon"><Bug/></div><div><b>BugFlow</b><small>ENGINEERING OS</small></div></div><div className="workspace"><span className="workspace-dot"/> ACME DEVELOPMENT <small>WORKSPACE</small></div><nav>
      <button className={tab==='overview'?'active':''} onClick={()=>setTab('overview')}><BarChart3/> Overview</button>
      <button className={tab==='issues'?'active':''} onClick={()=>setTab('issues')}><Bug/> Issue tracker <span className="nav-count">{issues.length}</span></button>
      <button className={tab==='new'?'active':''} onClick={()=>setTab('new')}><CirclePlus/> Create issue</button>
      <button className={tab==='sprints'?'active':''} onClick={()=>setTab('sprints')}><ClipboardList/> Sprints</button>
    </nav><div className="sidebar-bottom"><div className="secure"><ShieldCheck size={17}/><div><b>Workspace secure</b><small>JWT protected session</small></div></div><div className="profile"><div className="avatar">{user.name?.[0]}</div><div className="profile-text"><b>{user.name}</b><small>{roleLabel}</small></div><button className="icon-btn" onClick={signOut} title="Sign out"><LogOut size={17}/></button></div></div></aside>
    <main className="main"><header className="topbar"><div><span className="breadcrumb">Workspace / </span><b>{tab==='overview'?'Overview':tab==='issues'?'Issue tracker':tab==='new'?'Create issue':'Sprint planning'}</b></div><div className="top-actions"><span className="live"><i/> All systems operational</span><button className="icon-btn" onClick={load} title="Refresh"><RefreshCw size={17}/></button><div className="top-avatar">{user.name?.[0]}</div></div></header>
      <div className="content">{error&&<div className="alert"><AlertCircle size={17}/>{error}<button onClick={()=>setError('')}>×</button></div>}
      {tab==='overview'&&<><div className="page-heading"><div><span className="eyebrow">ENGINEERING OVERVIEW</span><h1>Good work starts with <em>clarity.</em></h1><p>Monitor product quality, team velocity and issue resolution.</p></div><button className="primary" onClick={()=>setTab('new')}><CirclePlus size={17}/> New issue</button></div>
      <div className="stats-grid"><Stat icon={<Bug/>} label="Total issues" value={summary?.totalIssues??'—'} tone="purple" sub="Across this workspace"/><Stat icon={<AlertCircle/>} label="Open issues" value={summary?.openIssues??'—'} tone="orange" sub="Need attention"/><Stat icon={<Activity/>} label="In progress" value={summary?.inProgressIssues??'—'} tone="blue" sub="Being investigated"/><Stat icon={<CheckCircle2/>} label="Bug-fix rate" value={`${summary?.bugFixRate??0}%`} tone="green" sub={`${summary?.resolvedIssues??0} resolved or closed`}/></div>
      <div className="dashboard-grid"><section className="panel chart-panel"><div className="panel-head"><div><h3>Issue activity</h3><p>Created vs resolved · last 6 months</p></div><span className="tag">MONTHLY</span></div><div className="chart"><ResponsiveContainer width="100%" height="100%"><BarChart data={monthly}><CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#edf0f5"/><XAxis dataKey="month" tick={{fontSize:11,fill:'#8791a5'}} axisLine={false} tickLine={false}/><YAxis tick={{fontSize:11,fill:'#8791a5'}} axisLine={false} tickLine={false}/><Tooltip/><Bar dataKey="created" name="Created" fill="#7767e8" radius={[5,5,0,0]}/><Bar dataKey="resolved" name="Resolved" fill="#35b98b" radius={[5,5,0,0]}/></BarChart></ResponsiveContainer></div><div className="legend"><span><i className="purple-dot"/> Created</span><span><i className="green-dot"/> Resolved</span></div></section>
      <section className="panel"><div className="panel-head"><div><h3>Issue status</h3><p>Current workload distribution</p></div></div><div className="status-list">{Object.entries(summary?.statusBreakdown||{}).map(([k,v])=><div className="status-row" key={k}><span className={`status-dot ${k.toLowerCase()}`}/><span>{k.replace('_',' ')}</span><b>{v}</b></div>)}</div><div className="resolution-box"><span>Average resolution time</span><b>{summary?.averageResolutionHours??0} <small>hours</small></b></div></section></div>
      <section className="panel table-panel"><div className="panel-head"><div><h3>Recently reported</h3><p>Latest issues across your projects</p></div><button className="text-btn" onClick={()=>setTab('issues')}>View all issues →</button></div><IssueTable issues={issues.slice(0,5)} updateIssue={updateIssue} onSelect={setSelected}/></section></>}
      {tab==='issues'&&<><div className="page-heading"><div><span className="eyebrow">QUALITY MANAGEMENT</span><h1>Issue <em>tracker.</em></h1><p>Track, prioritize and resolve software defects.</p></div><button className="primary" onClick={()=>setTab('new')}><CirclePlus size={17}/> New issue</button></div><section className="panel table-panel"><IssueTable issues={issues} updateIssue={updateIssue} onSelect={setSelected}/></section></>}
      {tab==='new'&&<><div className="page-heading"><div><span className="eyebrow">QUALITY MANAGEMENT</span><h1>Report an <em>issue.</em></h1><p>Capture clear details so your team can act quickly.</p></div></div><section className="panel form-panel"><form onSubmit={createIssue} className="issue-form"><label>Issue title<input required maxLength="180" placeholder="e.g. Login page validation error" value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label><label className="wide">Description<textarea required rows="5" placeholder="Describe the steps, expected result and actual result…" value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label><label>Priority<select value={form.priority} onChange={e=>setForm({...form,priority:e.target.value})}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select></label><label>Severity<select value={form.severity} onChange={e=>setForm({...form,severity:e.target.value})}><option>LOW</option><option>MEDIUM</option><option>HIGH</option><option>CRITICAL</option></select></label><label>Assign to<input type="email" value={form.assigneeEmail} onChange={e=>setForm({...form,assigneeEmail:e.target.value})}/></label><div className="predict-box"><div><Sparkles size={18}/><div><b>AI severity prediction</b><small>Estimate severity from the issue details.</small></div></div><button type="button" className="secondary" onClick={predict}>Predict severity</button>{prediction&&<span className="prediction-result">{prediction.severity} · {prediction.model}</span>}</div><div className="form-actions"><button type="button" className="secondary" onClick={()=>setTab('issues')}>Cancel</button><button className="primary">Create issue</button></div></form></section></>}
      {tab==='sprints'&&<><div className="page-heading"><div><span className="eyebrow">DELIVERY PLANNING</span><h1>Sprint <em>management.</em></h1><p>Organize work into focused delivery cycles.</p></div></div><section className="panel sprint-create"><form onSubmit={createSprint}><input placeholder="New sprint name" value={sprintName} onChange={e=>setSprintName(e.target.value)}/><button className="primary">Create sprint</button></form></section><div className="sprint-grid">{sprints.map(s=><section className="panel sprint-card" key={s.id}><div className="sprint-icon"><ClipboardList/></div><span className="tag">{s.status}</span><h3>{s.name}</h3><p>{s.startDate||'Start date not set'} → {s.endDate||'End date not set'}</p><b>{issues.filter(i=>i.sprintName===s.name).length} linked issues</b></section>)}</div></>}
      {selected&&<div className="modal-backdrop" onClick={()=>setSelected(null)}><div className="modal" onClick={e=>e.stopPropagation()}><div className="panel-head"><h3>Issue #{selected.id} discussion</h3><button className="icon-btn" onClick={()=>setSelected(null)}>×</button></div><p>{selected.title}</p><form onSubmit={e=>{e.preventDefault();addComment(selected.id)}}><textarea rows="3" placeholder="Write a comment…" value={comment[selected.id]||''} onChange={e=>setComment({...comment,[selected.id]:e.target.value})}/><button className="primary">Add comment</button></form></div></div>}
      </div></main></div>
}
function Stat({icon,label,value,tone,sub}){return <div className="stat-card"><div className={`stat-icon ${tone}`}>{icon}</div><span>{label}</span><strong>{value}</strong><small>{sub}</small></div>}
function IssueTable({issues,updateIssue,onSelect}){return <div className="table-wrap"><table><thead><tr><th>ISSUE</th><th>PRIORITY</th><th>SEVERITY</th><th>ASSIGNEE</th><th>STATUS</th><th>ACTION</th></tr></thead><tbody>{issues.map(i=><tr key={i.id}><td><b>{i.title}</b><small>BUG-{String(i.id).padStart(4,'0')} · {new Date(i.createdAt).toLocaleDateString()}</small></td><td><span className={`pill ${i.priority?.toLowerCase()}`}>{i.priority}</span></td><td>{i.severity}</td><td>{i.assigneeEmail||'Unassigned'}</td><td><select className="status-select" value={i.status} onChange={e=>updateIssue(i.id,{status:e.target.value})}><option>OPEN</option><option>IN_PROGRESS</option><option>RESOLVED</option><option>CLOSED</option></select></td><td><button className="icon-btn" title="Comments" onClick={()=>onSelect(i)}><MessageSquare size={16}/></button></td></tr>)}{issues.length===0&&<tr><td colSpan="6" className="empty">No issues yet. Create your first issue.</td></tr>}</tbody></table></div>}
