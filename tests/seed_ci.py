"""Only run against the isolated, newly created CI Docker database."""
import json, urllib.request, urllib.error, time, subprocess, os
base="http://127.0.0.1:8080/api/v1"
if os.environ.get("CI")!="true": raise SystemExit("CI-only fixture")
for _ in range(100):
    try:
        r=urllib.request.Request(base+"/auth/login",data=b"{}",headers={"Content-Type":"application/json"})
        urllib.request.urlopen(r,timeout=5)
    except urllib.error.HTTPError as e:
        if e.code==400:break
    except OSError:pass
    time.sleep(3)
else:raise RuntimeError("Gateway not ready")
for name,role in [("admin","ROLE_ADMIN"),("manager","ROLE_MANAGER")]:
    r=urllib.request.Request(base+"/auth/register",data=json.dumps({"email":name+"@example.org","password":"test-only-pass123"}).encode(),headers={"Content-Type":"application/json"})
    with urllib.request.urlopen(r,timeout=10) as f:assert f.status==201
    sql=f"UPDATE user_roles ur JOIN users u ON u.id=ur.user_id JOIN roles r ON r.name='{role}' SET ur.role_id=r.id WHERE u.email='{name}@example.org';"
    subprocess.run(["docker","compose","exec","-T","mysql","mysql","-uprojectflow","-p"+os.environ["MYSQL_APP_PASSWORD"],"people_db","-e",sql],check=True)
