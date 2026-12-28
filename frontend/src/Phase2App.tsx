import { FormEvent, useEffect, useState } from 'react';
import { auth, students, complaints, events, notices, notifications, analytics } from './services/api';
import type { AuthResponse, Student, Complaint, Event, EventRegistration, Notice, Role } from './types';
import StudentServices from './components/StudentServices';
import AdminServiceRequests from './components/AdminServiceRequests';

type Tab='overview'|'complaints'|'events'|'notices'|'notifications'|'profile'|'students'|'services'|'service-requests';
type Note={id:number;title:string;message:string;type:string;read:boolean;createdAt:string};
type Stats={totalStudents:number;totalComplaints:number;openComplaints:number;inProgressComplaints:number;resolvedComplaints:number;closedComplaints:number;totalEvents:number;upcomingEvents:number;totalNotices:number;resolutionRate:number;recentComplaints:{id:number;title:string;category?:string;status:string;studentName:string;createdAt:string}[]};
const r=()=>localStorage.getItem('campus_role') as Role|null;
const save=(a:AuthResponse)=>{localStorage.setItem('campus_token',a.token);localStorage.setItem('campus_role',a.role);localStorage.setItem('campus_email',a.email)};
const date=(v?:string)=>v?new Date(v).toLocaleString([], {dateStyle:'medium',timeStyle:'short'}):'—';
const pretty=(v:string)=>v.replaceAll('_',' ');
const initials=(v?:string)=>(v||'User').split(' ').map(x=>x[0]).slice(0,2).join('').toUpperCase();

function Auth({done}:{done:()=>void}){const [mode,setMode]=useState<'login'|'register'>('login');const [f,setF]=useState<any>({});const [err,setErr]=useState('');const [busy,setBusy]=useState(false);const set=(k:string,v:string)=>setF((x:any)=>({...x,[k]:v}));const submit=async(e:FormEvent)=>{e.preventDefault();setBusy(true);setErr('');try{const x=mode==='login'?await auth.login({email:f.email,password:f.password}):await auth.register(f);save(x.data);done()}catch(e:any){setErr(e.response?.data?.message||'Request failed. Check your details.')}finally{setBusy(false)}};return <main className="auth"><div className="auth-shell"><section className="auth-showcase"><div className="brand large">CS<span>MS</span></div><div><span className="eyebrow">Campus Services Management</span><h1>One digital home for your campus.</h1><p>Track requests, discover events, stay updated and manage student services from a single secure portal.</p></div><div className="auth-features"><span>✓ Secure access</span><span>✓ Real-time requests</span><span>✓ Campus updates</span></div></section><section className="auth-card"><div className="auth-mobile-brand"><div className="brand">CS<span>MS</span></div></div><span className="eyebrow">{mode==='login'?'Portal login':'Registration'}</span><h2>{mode==='login'?'Welcome back':'Create your account'}</h2><p>{mode==='login'?'Sign in to access campus services.':'Register once and start using the portal.'}</p><form onSubmit={submit}><label>Email<input required maxLength={100} type="email" value={f.email||''} onChange={e=>set('email',e.target.value)} /></label><label>Password<input required minLength={mode==='register'?8:1} maxLength={72} type="password" value={f.password||''} onChange={e=>set('password',e.target.value)} /></label>{mode==='register'&&<div className="form-grid compact"><label>Full name<input required maxLength={120} value={f.fullName||''} onChange={e=>set('fullName',e.target.value)}/></label><label>Roll number<input required maxLength={40} value={f.rollNumber||''} onChange={e=>set('rollNumber',e.target.value)}/></label><label>Department<input maxLength={100} value={f.department||''} onChange={e=>set('department',e.target.value)}/></label><label>Year<input maxLength={30} value={f.year||''} onChange={e=>set('year',e.target.value)}/></label></div>}{err&&<div className="error">{err}</div>}<button className="primary wide" disabled={busy}>{busy?'Please wait…':mode==='login'?'Sign in':'Create account'}</button></form><button className="link" onClick={()=>setMode(mode==='login'?'register':'login')}>{mode==='login'?'New student? Create an account':'Already registered? Sign in'}</button></section></div></main>}

function Layout({tab,setTab,logout,children}:{tab:Tab;setTab:(t:Tab)=>void;logout:()=>void;children:any}){
  const role=r();
  const nav:{id:Tab;label:string;icon:string}[]=[
    {id:'overview',label:'Overview',icon:'⌂'},
    {id:'complaints',label:'Complaints',icon:'✓'},
    {id:'events',label:'Events',icon:'◷'},
    {id:'notices',label:'Notices',icon:'!'},
    {id:'notifications',label:'Notifications',icon:'●'},
    ...(role==='ADMIN'
      ? [{id:'students' as Tab,label:'Students',icon:'♙'},{id:'service-requests' as Tab,label:'Service Requests',icon:'▣'}]
      : [{id:'services' as Tab,label:'Student Services',icon:'▣'},{id:'profile' as Tab,label:'Profile',icon:'○'}])
  ];
  return <div className="layout"><aside><div className="brand">CS<span>MS</span></div><div className="portal-label"><span className="status-dot"/>{role==='ADMIN'?'ADMIN PORTAL':'STUDENT PORTAL'}</div><nav>{nav.map(item=><button key={item.id} className={'nav '+(tab===item.id?'active':'')} onClick={()=>setTab(item.id)}><span className="nav-icon">{item.icon}</span>{item.label}</button>)}</nav><div className="sidebar-bottom"><div className="mini-user"><div className="mini-avatar">{initials(localStorage.getItem('campus_email')||'U')}</div><div><b>{role==='ADMIN'?'Administrator':'Student'}</b><small>{localStorage.getItem('campus_email')}</small></div></div><button className="nav logout" onClick={logout}>↪ Sign out</button></div></aside><section className="content"><header><div><small>Campus Services</small><h2>{nav.find(item=>item.id===tab)?.label||'Campus Services'}</h2></div><div className="header-actions"><span className="role-pill">{role}</span><NotificationBell onOpen={()=>setTab('notifications')}/></div></header>{children}</section></div>
}
function NotificationBell({onOpen}:{onOpen:()=>void}){const [count,setCount]=useState(0);const load=()=>notifications.unreadCount().then(x=>setCount(x.data)).catch(()=>{});useEffect(()=>{load();const id=setInterval(load,30000);return()=>clearInterval(id)},[]);return <button className="secondary" onClick={onOpen}>🔔 {count>0&&<b>{count}</b>}</button>}
function Intro({title,text}:{title:string;text:string}){return <div className="page-intro"><div><span className="eyebrow">Campus Services</span><h1>{title}</h1><p>{text}</p></div></div>}

function Overview({go}:{go:(t:Tab)=>void}){const admin=r()==='ADMIN';const [s,setS]=useState<Stats|null>(null);const [mine,setMine]=useState<Complaint[]>([]);const [err,setErr]=useState('');useEffect(()=>{if(admin)analytics.summary().then(x=>setS(x.data)).catch(()=>setErr('Analytics could not be loaded.'));else complaints.mine().then(x=>setMine(x.data)).catch(()=>setErr('Dashboard data could not be loaded.'))},[]);if(admin)return <><Intro title="Admin analytics" text="A real-time view of campus service operations."/>{err&&<div className="error page-error">{err}</div>}{s&&<><div className="stats"><div className="panel"><span className="eyebrow">Students</span><b className="big-number">{s.totalStudents}</b></div><div className="panel"><span className="eyebrow">Complaints</span><b className="big-number">{s.totalComplaints}</b></div><div className="panel"><span className="eyebrow">Resolution rate</span><b className="big-number">{s.resolutionRate.toFixed(1)}%</b></div></div><div className="stats"><div className="panel"><b>{s.openComplaints}</b><span>Open</span></div><div className="panel"><b>{s.inProgressComplaints}</b><span>In progress</span></div><div className="panel"><b>{s.resolvedComplaints}</b><span>Resolved</span></div></div><div className="dashboard-grid"><section className="panel"><span className="eyebrow">Campus content</span><h3>{s.upcomingEvents} upcoming events · {s.totalEvents} total events</h3><p>{s.totalNotices} published notices</p></section><section className="panel"><span className="eyebrow">Recent activity</span>{s.recentComplaints.map(c=><div className="activity" key={c.id}><span className="status-dot"/><div><b>{c.title}</b><small>{c.studentName} · {date(c.createdAt)}</small></div><span className="badge">{pretty(c.status)}</span></div>)}</section></div></>}</>;
return <><Intro title="Your campus command center" text="Manage complaints, discover events and stay informed."/><div className="stats"><button onClick={()=>go('complaints')}><span className="stat-icon">✓</span><b>{mine.length}</b><span>My complaints</span></button><button onClick={()=>go('events')}><span className="stat-icon">◷</span><b>→</b><span>Explore events</span></button><button onClick={()=>go('notifications')}><span className="stat-icon">●</span><b>!</b><span>Check notifications</span></button></div><section className="panel"><span className="eyebrow">Recent complaints</span>{mine.slice(0,5).map(c=><div className="activity" key={c.id}><div><b>{c.title}</b><small>{date(c.createdAt)}</small></div><span className="badge">{pretty(c.status)}</span></div>)}{!mine.length&&<div className="empty small">No complaints yet.</div>}</section></>}

function Complaints(){const admin=r()==='ADMIN';const [items,setItems]=useState<Complaint[]>([]);const [q,setQ]=useState('');const [status,setStatus]=useState('ALL');const [form,setForm]=useState({title:'',description:'',category:''});const [msg,setMsg]=useState('');const load=()=>{const p=admin?complaints.all():complaints.mine();p.then(x=>setItems(x.data)).catch(()=>setMsg('Could not load complaints.'))};useEffect(()=>{void load()},[]);const filtered=items.filter(c=>(status==='ALL'||c.status===status)&&(c.title+' '+c.description+' '+(c.category||'')).toLowerCase().includes(q.toLowerCase()));const submit=async(e:FormEvent)=>{e.preventDefault();try{await complaints.create(form);setMsg('Complaint submitted.');setForm({title:'',description:'',category:''});load()}catch{setMsg('Could not submit complaint')}};return <><Intro title="Complaints" text={admin?'Review and resolve student requests.':'Submit an issue and track its progress.'}/>{msg&&<div className="success page-error">{msg}</div>}<div className="toolbar"><div className="search"><span>⌕</span><input placeholder="Search complaints…" value={q} onChange={e=>setQ(e.target.value)}/></div><div className="filter-group">{['ALL','OPEN','IN_PROGRESS','RESOLVED','CLOSED'].map(x=><button className={'filter '+(status===x?'active':'')} key={x} onClick={()=>setStatus(x)}>{pretty(x)}</button>)}</div></div>{!admin&&<form className="panel form-grid create-panel" onSubmit={submit}><div className="form-heading"><span className="eyebrow">New request</span><h3>Submit a complaint</h3></div><label>Title<input required maxLength={120} value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label><label>Category<input maxLength={60} value={form.category} onChange={e=>setForm({...form,category:e.target.value})}/></label><label className="full">Description<textarea required maxLength={3000} value={form.description} onChange={e=>setForm({...form,description:e.target.value})}/></label><button className="primary">Submit complaint</button></form>}<div className="list">{filtered.map(c=><article className="panel item" key={c.id}><div className="item-main"><div className="item-top"><span className="badge">{pretty(c.status)}</span><small>{date(c.createdAt)}</small></div><h3>{c.title}</h3><p>{c.description}</p><small className="meta">{c.category||'General'}{admin&&c.student?' · '+c.student.fullName+' · '+c.student.rollNumber:''}</small></div>{admin&&<select value={c.status} onChange={async e=>{await complaints.status(c.id,e.target.value);load()}}><option>OPEN</option><option>IN_PROGRESS</option><option>RESOLVED</option><option>CLOSED</option></select>}</article>)}{!filtered.length&&<div className="empty">No complaints found.</div>}</div></>}

function Events(){
  const admin=r()==='ADMIN';
  const [items,setItems]=useState<Event[]>([]);
  const [editing,setEditing]=useState<number|null>(null);
  const [form,setForm]=useState<Event>({title:'',description:'',eventDate:'',venue:'',organizer:''});
  const [registeredIds,setRegisteredIds]=useState<Set<number>>(new Set());
  const [studentPhone,setStudentPhone]=useState('');
  const [selectedEvent,setSelectedEvent]=useState<Event|null>(null);
  const [phone,setPhone]=useState('');
  const [registrationBusy,setRegistrationBusy]=useState(false);
  const [message,setMessage]=useState('');
  const [error,setError]=useState('');
  const [expandedEventId,setExpandedEventId]=useState<number|null>(null);
  const [registrations,setRegistrations]=useState<Record<number,EventRegistration[]>>({});
  const [registrationLoadingId,setRegistrationLoadingId]=useState<number|null>(null);

  const load=async()=>{
    try{
      const response=await events.list();
      setItems(response.data);
      setError('');
    }catch{
      setError('Events could not be loaded. Please refresh the page.');
    }
  };

  useEffect(()=>{
    void load();
    if(!admin){
      students.profile().then(response=>setStudentPhone(response.data.phone||'')).catch(()=>setStudentPhone(''));
      events.myRegistrations().then(response=>{
        setRegisteredIds(new Set<number>(response.data.map((item:EventRegistration)=>item.eventId)));
      }).catch(()=>setError('Your event registrations could not be loaded.'));
    }
  },[]);

  const clearForm=()=>{setEditing(null);setForm({title:'',description:'',eventDate:'',venue:'',organizer:''})};

  const submit=async(e:FormEvent)=>{
    e.preventDefault();
    setError('');
    setMessage('');
    try{
      if(editing)await events.update(editing,form);
      else await events.create(form);
      setMessage(editing?'Event updated successfully.':'Event created successfully.');
      clearForm();
      await load();
    }catch(err:any){
      setError(err.response?.data?.message||'The event could not be saved.');
    }
  };

  const openRegistration=(event:Event)=>{
    setSelectedEvent(event);
    setPhone(studentPhone);
    setError('');
    setMessage('');
  };

  const submitRegistration=async(e:FormEvent)=>{
    e.preventDefault();
    if(!selectedEvent?.id)return;
    setRegistrationBusy(true);
    setError('');
    try{
      await events.register(selectedEvent.id,{phone});
      setRegisteredIds(current=>new Set(current).add(selectedEvent.id!));
      setMessage(`Your registration for ${selectedEvent.title} is confirmed.`);
      setSelectedEvent(null);
    }catch(err:any){
      setError(err.response?.data?.message||'Registration failed. Please try again.');
    }finally{
      setRegistrationBusy(false);
    }
  };

  const toggleRegistrations=async(eventId:number)=>{
    if(expandedEventId===eventId){
      setExpandedEventId(null);
      return;
    }
    setExpandedEventId(eventId);
    if(registrations[eventId])return;
    setRegistrationLoadingId(eventId);
    try{
      const response=await events.registrations(eventId);
      setRegistrations(current=>({...current,[eventId]:response.data}));
    }catch(err:any){
      setError(err.response?.data?.message||'Could not load event registrations.');
    }finally{
      setRegistrationLoadingId(null);
    }
  };

  const dateLabel=(value:string)=>new Date(value).toLocaleDateString([], {day:'numeric',month:'short',year:'numeric'});
  return <>
    <Intro title="Events" text={admin?'Create campus events and manage student registrations.':'Discover upcoming campus activities and reserve your place.'}/>
    {error&&<div className="error page-error" role="alert">{error}</div>}
    {message&&<div className="success page-error" role="status">{message}</div>}
    {admin&&<form className="panel form-grid create-panel" onSubmit={submit}>
      <div className="form-heading"><span className="eyebrow">Event management</span><h3>{editing?'Edit event':'Create an event'}</h3></div>
      <label>Title<input required maxLength={160} value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label>
      <label>Date<input required type="datetime-local" value={form.eventDate} onChange={e=>setForm({...form,eventDate:e.target.value})}/></label>
      <label>Venue<input maxLength={160} value={form.venue||''} onChange={e=>setForm({...form,venue:e.target.value})}/></label>
      <label>Organizer<input maxLength={120} value={form.organizer||''} onChange={e=>setForm({...form,organizer:e.target.value})}/></label>
      <label className="full">Description<textarea maxLength={5000} value={form.description||''} onChange={e=>setForm({...form,description:e.target.value})}/></label>
      <div className="form-actions">
        <button type="button" className="secondary" onClick={clearForm}>Clear</button>
        <button className="primary">{editing?'Save changes':'Create event'}</button>
      </div>
    </form>}
    {items.length===0?<div className="empty">{error?'Events are unavailable right now.':'No events have been published yet.'}</div>:<div className="event-list">
      {items.map(event=><article className="panel event-card" key={event.id}>
        <div className="event-date"><b>{event.eventDate?new Date(event.eventDate).getDate():'—'}</b><span>{event.eventDate?new Date(event.eventDate).toLocaleDateString([], {month:'short'}).toUpperCase():'TBA'}</span></div>
        <div className="event-card-body">
          <div className="event-card-heading"><span className="eyebrow">{event.organizer||'Campus'}</span>{event.eventDate&&new Date(event.eventDate)<new Date()&&<span className="badge">Past event</span>}</div>
          <h3>{event.title}</h3>
          <p>{event.description||'No description provided.'}</p>
          <div className="card-meta"><span>◷ {date(event.eventDate)}</span><span>⌖ {event.venue||'Venue TBA'}</span></div>
          {admin?<div className="event-admin-actions">
            <button className="secondary" type="button" onClick={()=>{setEditing(event.id!);setForm({...event,eventDate:event.eventDate?.slice(0,16)||''});window.scrollTo({top:0,behavior:'smooth'})}}>Edit</button>
            <button className="secondary" type="button" onClick={()=>void toggleRegistrations(event.id!)}> {expandedEventId===event.id?'Hide registrations':'View registrations'} </button>
            <button className="danger" type="button" onClick={async()=>{if(window.confirm('Delete this event?')){try{await events.remove(event.id!);setMessage('Event deleted.');await load()}catch(err:any){setError(err.response?.data?.message||'Could not delete event.')}}}}>Delete</button>
          </div>:<div className="event-student-actions">
            {registeredIds.has(event.id!)?<span className="success registration-confirmed">✓ Registered</span>:new Date(event.eventDate)<new Date()?<span className="meta">Registration closed</span>:<button className="primary" type="button" onClick={()=>openRegistration(event)}>Register for event</button>}
          </div>}
          {admin&&expandedEventId===event.id&&<section className="registrations-panel">
            <div className="section-heading"><div><span className="eyebrow">Attendees</span><h4>Registrations ({registrations[event.id!]?.length??0})</h4></div></div>
            {registrationLoadingId===event.id?<div className="empty small">Loading registrations…</div>:!registrations[event.id!]?.length?<div className="empty small">No students have registered for this event yet.</div>:<div className="table">
              <div className="tr registration-row head"><span>Student</span><span>Roll number</span><span>Email</span><span>Phone</span></div>
              {registrations[event.id!].map(reg=><div className="tr registration-row" key={reg.id}><strong>{reg.fullName}</strong><span>{reg.rollNumber}</span><span>{reg.email}</span><span>{reg.phone}</span></div>)}
            </div>}
          </section>}
        </div>
      </article>)}
    </div>}
    {selectedEvent&&<div className="modal-overlay" role="presentation" onClick={e=>{if(e.target===e.currentTarget)setSelectedEvent(null)}}>
      <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="event-registration-title">
        <div className="modal-header"><div><span className="eyebrow">Event registration</span><h2 id="event-registration-title">{selectedEvent.title}</h2><p>Your name, email, and roll number will be taken from your student account.</p></div><button className="modal-close" type="button" aria-label="Close" onClick={()=>setSelectedEvent(null)}>×</button></div>
        <div className="registration-identity"><b>{localStorage.getItem('campus_email')}</b><span>Student account</span></div>
        <form className="form-grid" onSubmit={submitRegistration}>
          <label className="full">Contact phone number<input required pattern="[0-9+() -]{7,20}" title="Enter a valid phone number" value={phone} onChange={e=>setPhone(e.target.value)} placeholder="e.g. 9876543210"/></label>
          <div className="form-actions"><button type="button" className="secondary" onClick={()=>setSelectedEvent(null)}>Cancel</button><button className="primary" disabled={registrationBusy}>{registrationBusy?'Registering…':'Confirm registration'}</button></div>
        </form>
      </section>
    </div>}
  </>;
}

function Notices(){const admin=r()==='ADMIN';const [items,setItems]=useState<Notice[]>([]);const [editing,setEditing]=useState<number|null>(null);const [form,setForm]=useState<Notice>({title:'',content:'',category:''});const load=()=>notices.list().then(x=>setItems(x.data));useEffect(()=>{void load()},[]);const submit=async(e:FormEvent)=>{e.preventDefault();if(editing)await notices.update(editing,form);else await notices.create(form);setEditing(null);setForm({title:'',content:'',category:''});load()};return <><Intro title="Notices" text="Official announcements and important campus updates."/>{admin&&<form className="panel form-grid create-panel" onSubmit={submit}><div className="form-heading"><span className="eyebrow">Communication</span><h3>{editing?'Edit notice':'Publish a notice'}</h3></div><label>Title<input required maxLength={160} value={form.title} onChange={e=>setForm({...form,title:e.target.value})}/></label><label>Category<input maxLength={60} value={form.category} onChange={e=>setForm({...form,category:e.target.value})}/></label><label className="full">Content<textarea required maxLength={5000} value={form.content} onChange={e=>setForm({...form,content:e.target.value})}/></label><div className="form-actions"><button type="button" className="secondary" onClick={()=>{setEditing(null);setForm({title:'',content:'',category:''})}}>Clear</button><button className="primary">{editing?'Save changes':'Publish notice'}</button></div></form>}<div className="list">{items.map(x=><article className="panel item notice-item" key={x.id}><div className="notice-mark">!</div><div className="item-main"><div className="item-top"><span className="badge">{x.category||'NOTICE'}</span><small>{date(x.publishedAt)}</small></div><h3>{x.title}</h3><p>{x.content}</p></div>{admin&&<div className="form-actions"><button className="secondary" onClick={()=>{setEditing(x.id!);setForm(x)}}>Edit</button><button className="danger" onClick={async()=>{if(confirm('Delete this notice?')){await notices.remove(x.id!);load()}}}>Delete</button></div>}</article>)}</div></>}

function Notifications(){const [items,setItems]=useState<Note[]>([]);const [msg,setMsg]=useState('');const load=()=>notifications.list().then(x=>setItems(x.data)).catch(()=>setMsg('Could not load notifications.'));useEffect(()=>{void load()},[]);return <><Intro title="Notifications" text="Stay up to date with complaint and campus activity."/>{items.some(x=>!x.read)&&<button className="primary" onClick={async()=>{await notifications.markAllRead();load()}}>Mark all as read</button>}{msg&&<div className="error page-error">{msg}</div>}<div className="list" style={{marginTop:16}}>{items.map(n=><article className="panel item" key={n.id} style={{opacity:n.read?.7:1}}><div className="item-main"><div className="item-top"><span className="badge">{n.type.replaceAll('_',' ')}</span><small>{date(n.createdAt)}</small></div><h3>{n.title}{!n.read&&' •'}</h3><p>{n.message}</p></div>{!n.read&&<button className="secondary" onClick={async()=>{await notifications.markRead(n.id);load()}}>Mark read</button>}</article>)}{!items.length&&<div className="empty">You're all caught up.</div>}</div></>}

function Profile(){const [s,setS]=useState<Student|null>(null);const [editing,setEditing]=useState(false);const load=()=>students.profile().then(x=>setS(x.data));useEffect(()=>{void load()},[]);if(!s)return <div className="empty">Loading profile…</div>;return <><Intro title="Profile" text="Keep your student information accurate."/><section className="panel profile"><div className="profile-head"><div className="avatar">{initials(s.fullName)}</div><div><span className="eyebrow">Student profile</span><h2>{s.fullName}</h2><p>{s.rollNumber} · {s.department||'Department not set'}</p></div></div>{editing?<form className="form-grid" onSubmit={async e=>{e.preventDefault();await students.update(s);setEditing(false);load()}}><label>Full name<input required maxLength={120} value={s.fullName} onChange={e=>setS({...s,fullName:e.target.value})}/></label><label>Department<input maxLength={100} value={s.department||''} onChange={e=>setS({...s,department:e.target.value})}/></label><label>Year<input maxLength={30} value={s.year||''} onChange={e=>setS({...s,year:e.target.value})}/></label><label>Phone<input maxLength={20} value={s.phone||''} onChange={e=>setS({...s,phone:e.target.value})}/></label><button className="primary">Save profile</button></form>:<><dl><dt>Email</dt><dd>{s.user?.email||localStorage.getItem('campus_email')}</dd><dt>Roll number</dt><dd>{s.rollNumber}</dd><dt>Department</dt><dd>{s.department||'—'}</dd><dt>Year</dt><dd>{s.year||'—'}</dd><dt>Phone</dt><dd>{s.phone||'—'}</dd></dl><button className="primary" onClick={()=>setEditing(true)}>Edit profile</button></>}</section></>}
function Students(){const [items,setItems]=useState<Student[]>([]);useEffect(()=>{students.all().then(x=>setItems(x.data))},[]);return <><Intro title="Students" text="Student directory for campus administration."/><section className="panel table"><div className="tr head"><span>Name</span><span>Roll number</span><span>Department</span><span>Year</span></div>{items.map(s=><div className="tr" key={s.id}><strong>{s.fullName}</strong><span>{s.rollNumber}</span><span>{s.department||'—'}</span><span>{s.year||'—'}</span></div>)}</section></>}

export default function Phase2App(){
  const [logged,setLogged]=useState(!!localStorage.getItem('campus_token'));
  const [tab,setTab]=useState<Tab>('overview');
  const logout=()=>{
    localStorage.removeItem('campus_token');
    localStorage.removeItem('campus_role');
    localStorage.removeItem('campus_email');
    setLogged(false);
    setTab('overview');
  };
  useEffect(()=>{
    const handleUnauthorized=()=>{
      localStorage.removeItem('campus_token');
      localStorage.removeItem('campus_role');
      localStorage.removeItem('campus_email');
      setLogged(false);
      setTab('overview');
    };
    window.addEventListener('campus:unauthorized',handleUnauthorized);
    return ()=>window.removeEventListener('campus:unauthorized',handleUnauthorized);
  },[]);
  if(!logged)return <Auth done={()=>{setLogged(true);setTab('overview')}}/>;
  let page:any;
  switch(tab){
    case 'overview': page=<Overview go={setTab}/>; break;
    case 'complaints': page=<Complaints/>; break;
    case 'events': page=<Events/>; break;
    case 'notices': page=<Notices/>; break;
    case 'notifications': page=<Notifications/>; break;
    case 'profile': page=<Profile/>; break;
    case 'students': page=<Students/>; break;
    case 'services': page=<StudentServices/>; break;
    case 'service-requests': page=<AdminServiceRequests/>; break;
    default: page=<Overview go={setTab}/>;
  }
  return <Layout tab={tab} setTab={setTab} logout={logout}>{page}</Layout>;
}
