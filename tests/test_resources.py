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
import concurrent.futures
a=login("admin"); m=login("manager"); e=login("worker"); o=login("outsider"); other=login("other"); m2=login("manager2")
pid=req("/projects",token=m)[0]["id"]; path=f"/resources/projects/{pid}"
uid=req("/users/me",token=e)["id"]
skill=req("/skills","POST",{"name":"Java"},a,201)
req(f"/employees/{uid}/profile","PATCH",{"hourlyRate":500,"weeklyCapacityHours":40,"skills":[{"skillId":skill["id"],"level":4}]},a)
# security, scope
req(path,expected=401);req(path,token=o,expected=403);req(path,token=m2,expected=403)
assert not req(path,token=m)["configured"]
req(path+"/budget","PUT",{"amount":10000},e,403)
req(path+"/budget","PUT",{"amount":10000},m,200)
req(path+"/budget","PUT",{"amount":-1},m,400)
req(path+"/suggestions?skill=Java&hours=20",token=e,expected=403)
s=req(path+"/suggestions?skill=Java&hours=20",token=m)
assert s[0]["id"]==uid and s[0]["estimatedCost"]==10000 and s[0]["matchLevel"]==4
req(path+"/estimates","POST",{"title":"Java development","category":"LABOR","employeeId":uid,"quantity":20},m,201)
line=req(path+"/estimates","POST",{"title":"Licence","category":"SOFTWARE","quantity":2,"unitRate":1250},m,201)
assert req(path,token=a)["estimated"]==12500
assert req(path,token=e)["estimates"]==[]
req(path+"/estimates/"+str(line["id"]),"DELETE",token=m,expected=204)
assert req(path,token=m)["estimated"]==10000
def expense(title,amount,token=e,expected=201):
    return req(path+"/expenses","POST",{"title":title,"category":"SOFTWARE","amount":amount,"justification":"Project work"},token,expected)
def review(x,status,note="",token=m,expected=200):
    return req(path+"/expenses/"+str(x["id"]),"PATCH",{"status":status,"note":note},token,expected)
expense("Impossible",10001,expected=409)
x=expense("Licence",2000); y=expense("Training",1000,other)
assert req(path,token=m)["remaining"]==10000
assert len(req(path,token=e)["expenses"])==1 and req(path,token=e)["expenses"][0]["id"]==x["id"]
review(x,"APPROVED",token=e,expected=403)
review(x,"REJECTED",expected=400)
review(x,"REJECTED","Not required")
assert req(path,token=m)["remaining"]==10000
review(y,"APPROVED")
assert req(path,token=m)["remaining"]==9000
review(y,"APPROVED",expected=409)
req(path+"/budget","PUT",{"amount":999},m,409)
# two pending requests individually fit but together exceed remaining
r1=expense("Concurrent A",6000); r2=expense("Concurrent B",6000)
def race(r):
    try:
        review(r,"APPROVED")
        return 200
    except AssertionError as ex:
        assert ex.args[0][2]==409,ex
        return 409
with concurrent.futures.ThreadPoolExecutor() as pool:
    results=list(pool.map(race,[r1,r2]))
assert sorted(results)==[200,409],results
assert req(path,token=m)["remaining"]==3000
print("RESOURCE TESTS PASSED",flush=True)
