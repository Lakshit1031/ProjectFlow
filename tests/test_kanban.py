import urllib.request as u, urllib.error, json, time
op=u.build_opener(u.ProxyHandler({}))
base="http://127.0.0.1:8080/api/v1"
def req(path,method="GET",body=None,token=None,expected=200):
    r=u.Request(base+path,data=json.dumps(body).encode() if body is not None else None,method=method,headers={'Content-Type':'application/json',**({'Authorization':'Bearer '+token} if token else {})})
    try:
        with op.open(r,timeout=15) as f:
            status=f.status
            raw=f.read()
    except urllib.error.HTTPError as e:
        status=e.code
        raw=e.read()
    if status!=expected: raise AssertionError((method,path,status,expected,raw[:250]))
    print(method,path,status,flush=True)
    return json.loads(raw) if raw and status in [200,201] else None
def login(name):
    return req("/auth/login","POST",{"email":name+"@example.org","password":"test-only-pass123"})['token']
for _ in range(80):
    try:
        req('/auth/login','POST',{},expected=400)
        break
    except (OSError,AssertionError):time.sleep(3)
else: raise RuntimeError("Gateway failed to become ready")
for name,role in [('worker',None),('other',None),('outsider',None),('manager2','ROLE_MANAGER')]:
    req('/auth/register','POST',{'email':name+'@example.org','password':'test-only-pass123'},expected=201)
a=login('admin')
m=login('manager')
e=login('worker')
other=login('other')
o=login('outsider')
# Current identity matches database.
uid=req('/users/me',token=e)['id']
oid=req('/users/me',token=other)['id']
mid=req('/users/me',token=m)['id']
directory=req('/users',token=a)
m2id=next(u['id'] for u in directory if u['email']=='manager2@example.org')
m2_employee=login('manager2')

req(f'/users/{m2id}/role','PATCH',{'role':'ROLE_MANAGER'},a)

req('/users/me',token=m2_employee,expected=401)
req('/projects',token=m2_employee,expected=401)

m2=login('manager2')

assert req('/users/me',token=m2)['role']=='ROLE_MANAGER'

req(f'/users/{m2id}/role','PATCH',{'role':'ROLE_EMPLOYEE'},a)

req('/projects','POST',{
    'name':'Rejected stale session',
    'managerId':m2id,
    'startDate':'2027-01-01',
    'endDate':'2027-03-31'
},m2,401)

req(f'/users/{m2id}/role','PATCH',{'role':'ROLE_MANAGER'},a)

req('/users/me',token=m2,expected=401)

m2=login('manager2')

assert req('/users/me',token=m2)['role']=='ROLE_MANAGER'
p=req('/projects','POST',{'name':'Kanban test','managerId':mid,'startDate':'2027-01-01','endDate':'2027-03-31'},m,201)
pid=p['id']; path=f'/projects/{pid}/tasks'
for i in [uid,oid]:req(f'/projects/{pid}/members/{i}','PUT',token=m,expected=204)
task={'title':'Build login','description':'JWT integration','assigneeId':uid,'priority':'HIGH','dueDate':'2027-01-20'}
req(path,'POST',task,e,403)
req(path,'POST',task,a,403)
req(path,'POST',task,m2,403)
req(path,'POST',{**task,'assigneeId':m2id},m,400)
req(path,'POST',{**task,'dueDate':'2028-01-01'},m,400)
t=req(path,'POST',task,m,201)
req(f'/projects/{pid}/status','PATCH',{'status':'COMPLETED'},m,409)
req(f'/projects/{pid}/status','PATCH',{'status':'IN_PROGRESS'},m2,403)
req(f'/projects/{pid}/status','PATCH',{'status':'IN_PROGRESS'},m,200)
tid=t['id']; update=f'{path}/{tid}/status'
def change(token,status,note,version,expected=200):
    return req(update,'PATCH',{'status':status,'note':note,'version':version},token,expected)
assert len(req(path,token=a))==1
assert len(req(path,token=e))==1
assert req(path,token=other)==[]
req(path,token=o,expected=403)
req(path,token=m2,expected=403)
req(path,expected=401)
change(other,'IN_PROGRESS','',t['version'],403)
change(m,'DONE','',t['version'],403)
change(e,'DONE','',t['version'],403)
t=change(e,'IN_PROGRESS','',t['version'])
change(e,'IN_REVIEW','',t['version'],400)
change(e,'IN_REVIEW','Work complete',t['version']-1,409)
t=change(e,'IN_REVIEW','Work complete',t['version'])
change(e,'DONE','',t['version'],403)
change(m2,'DONE','',t['version'],403)
change(m,'IN_PROGRESS','',t['version'],400)
t=change(m,'IN_PROGRESS','Add tests',t['version'])
assert t['status']=='IN_PROGRESS' and t['reviewNote']=='Add tests'
t=change(e,'IN_REVIEW','Added tests',t['version'])
t=change(m,'DONE','Verified',t['version'])
assert t['status']=='DONE' and t['reviewedBy']==mid
assert req(path,token=e)[0]['status']=='DONE'
assert req(f'/projects/{pid}/status','PATCH',{'status':'COMPLETED'},m)['status']=='COMPLETED'
req(path,'POST',task,m,409)
req(f'/projects/{pid}/status','PATCH',{'status':'IN_PROGRESS'},m,200)
print('API TESTS PASSED',flush=True)
