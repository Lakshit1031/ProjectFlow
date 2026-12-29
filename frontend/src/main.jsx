import React, { useState as state, useEffect } from "react";
import { createRoot } from "react-dom/client";
import {
  Layers,
  Users,
  BriefcaseBusiness,
  Tags,
  ArrowRight,
  Eye,
  EyeOff,
  Mail,
  LockKeyhole,
  LogOut,
  Search,
  Plus,
  Trash2,
  X,
  UserRound,
  RefreshCw,
  SlidersHorizontal,
} from "lucide-react";
import "bootstrap/dist/css/bootstrap.min.css";
import "@fontsource-variable/manrope";
import "./style.css";
import Projects from "./Projects";
import Activity from "./Activity";
import { api, getToken, setToken } from "./api";

const role = (u) => u.role.slice(5).toLowerCase();
function Logo() {
  return (
    <strong className="logo">
      <Layers size={30} />
      ProjectFlow
    </strong>
  );
}
function Login({ enter, message }) {
  const [register, toggle] = state(false),
    [email, E] = state(""),
    [pass, P] = state(""),
    [show, S] = state(false),
    [busy, B] = state(false),
    [error, F] = state(message),
    [notice, N] = state("");
  async function submit(e) {
    e.preventDefault();
    B(true);
    F("");
    N("");
    try {
      const data = await api(
        "/auth/" + (register ? "register" : "login"),
        "POST",
        { email: email.trim(), password: pass },
      );
      if (register) {
        toggle(false);
        P("");
        S(false);
        N("Employee account created. Sign in to continue.");
      } else {
        setToken(data.token);
        enter(await api("/users/me"));
      }
    } catch (e) {
      setToken("");
      F(e.message);
    } finally {
      B(false);
    }
  }
  return (
    <main className="login">
      <aside>
        <Logo />
        <div className="intro">
          <small>PEOPLE WORKSPACE</small>
          <h1>
            Every project
            <br />
            starts with <em>people.</em>
          </h1>
          <p>
            Bring your team, skills and capacity together
            <br /> in one place.
          </p>
        </div>
      </aside>
      <section>
        <form onSubmit={submit}>
          <div className="mobileLogo">
            <Logo />
          </div>
          <h2>{register ? "Create your account" : "Welcome back"}</h2>
          <p>
            {register
              ? "Join ProjectFlow as an employee."
              : "Sign in to your ProjectFlow workspace."}
          </p>
          {error && (
            <div role="alert" className="alert alert-danger">
              {error}
            </div>
          )}
          {notice && <div className="alert alert-success">{notice}</div>}
          <label htmlFor="email">Email address</label>
          <div className="field">
            <Mail />
            <input
              id="email"
              type="email"
              autoComplete="username"
              required
              maxLength={254}
              placeholder="you@company.com"
              value={email}
              onChange={(e) => E(e.target.value)}
            />
          </div>
          <label htmlFor="pw">Password</label>
          <div className="field">
            <LockKeyhole />
            <input
              id="pw"
              required
              minLength={register ? 12 : 1}
              maxLength={register ? 64 : undefined}
              type={show ? "text" : "password"}
              autoComplete={register ? "new-password" : "current-password"}
              placeholder={
                register ? "12–64 characters" : "Enter your password"
              }
              value={pass}
              onChange={(e) => P(e.target.value)}
            />
            <button
              type="button"
              aria-label={show ? "Hide password" : "Show password"}
              onClick={() => S(!show)}
            >
              {show ? <EyeOff /> : <Eye />}
            </button>
          </div>
          <button disabled={busy} className="btn btn-primary w-100 mt-4">
            {busy ? "Please wait…" : register ? "Create account" : "Sign in"}{" "}
            <ArrowRight size={18} />
          </button>
          <p className="text-center mt-4">
            {register ? "Already registered?" : "New to ProjectFlow?"}{" "}
            <button
              disabled={busy}
              type="button"
              onClick={() => {
                toggle(!register);
                F("");
                N("");
                P("");
                S(false);
              }}
            >
              {register ? "Sign in" : "Create account"}
            </button>
          </p>
        </form>
      </section>
    </main>
  );
}
function Dialog({ title, close, children }) {
  const ref = React.useRef();
  useEffect(() => {
    const el = ref.current;
    el.showModal();
    return () => el.close();
  }, []);
  return (
    <dialog
      ref={ref}
      onCancel={(e) => {
        e.preventDefault();
        close();
      }}
    >
      <div className="rowline">
        <h3>{title}</h3>
        <button aria-label="Close" onClick={close}>
          <X />
        </button>
      </div>
      {children}
    </dialog>
  );
}
function Editor({ item, skills, close, done }) {
  const { type, user: u } = item,
    [busy, B] = state(false),
    [error, F] = state(""),
    [ready, R] = state(type !== "Profile"),
    [links, L] = state([]),
    [profile, A] = state({}),
    [value, V] = state(type === "Role" ? u.role : "");
  const endpoint = "/employees/" + u?.id + "/profile";
  useEffect(() => {
    if (type !== "Profile") return;
    let live = true;
    api(endpoint)
      .then((p) => {
        if (live) {
          A(p);
          L(p.skills);
          R(true);
        }
      })
      .catch((e) => {
        if (live) {
          if (e.status === 404 && e.message === "Profile not found") R(true);
          else F(e.message);
        }
      });
    return () => {
      live = false;
    };
  }, []);
  async function submit(e) {
    e.preventDefault();
    B(true);
    F("");
    try {
      if (type === "Profile") {
        if (new Set(links.map((l) => Number(l.skillId))).size !== links.length)
          throw Error("Choose each skill only once.");
        await api(endpoint, "PATCH", {
          hourlyRate: Number(profile.hourlyRate),
          weeklyCapacityHours: Number(profile.weeklyCapacityHours),
          skills: links.map((l) => ({
            skillId: Number(l.skillId),
            level: Number(l.level),
          })),
        });
      } else if (type === "Skill")
        await api("/skills", "POST", { name: value.trim() });
      else
        await api(
          "/users/" + u.id + "/" + type.toLowerCase(),
          "PATCH",
          type === "Role" ? { role: value } : { enabled: !u.enabled },
        );
      done(type === "Skill" ? "Skill added" : type + " updated");
    } catch (e) {
      F(e.message);
      B(false);
    }
  }
  const update = (i, key, v) =>
    L(links.map((l, j) => (i === j ? { ...l, [key]: v } : l)));
  const action =
    type === "Status"
      ? u.enabled
        ? "Disable account"
        : "Enable account"
      : type === "Skill"
        ? "Add skill"
        : "Save changes";
  return (
    <Dialog
      title={
        type === "Profile"
          ? "Employee profile"
          : type === "Role"
            ? "Change role"
            : action
      }
      close={() => !busy && close()}
    >
      {u && <p>{u.email}</p>}
      {error && <div className="alert alert-danger">{error}</div>}
      {!ready ? (
        !error && "Loading profile…"
      ) : (
        <form onSubmit={submit}>
          {type === "Role" && (
            <>
              <label htmlFor="role">Account role</label>
              <select
                id="role"
                className="form-select"
                value={value}
                onChange={(e) => V(e.target.value)}
              >
                <option value="ROLE_EMPLOYEE">Employee</option>
                <option value="ROLE_MANAGER">Manager</option>
              </select>
            </>
          )}
          {type === "Status" && (
            <p>
              {u.enabled
                ? "This user will lose access to login. Their account records will remain."
                : "This user will be able to sign in again."}
            </p>
          )}
          {type === "Skill" && (
            <>
              <label htmlFor="skill">Skill name</label>
              <input
                id="skill"
                className="form-control"
                required
                maxLength={100}
                value={value}
                onChange={(e) => V(e.target.value)}
                placeholder="e.g. Spring Boot"
              />
            </>
          )}
          {type === "Profile" && (
            <>
              <div className="row">
                {[
                  ["hourlyRate", "Hourly rate"],
                  ["weeklyCapacityHours", "Hours per week"],
                ].map(([key, text]) => (
                  <div className="col-6" key={key}>
                    <label htmlFor={key}>{text}</label>
                    <input
                      id={key}
                      className="form-control"
                      type="number"
                      step=".01"
                      min="0"
                      max={key === "hourlyRate" ? 9999999999.99 : 168}
                      required
                      value={profile[key] ?? ""}
                      onChange={(e) => A({ ...profile, [key]: e.target.value })}
                    />
                  </div>
                ))}
              </div>
              <div className="rowline mt-4">
                <b>Skills & proficiency</b>
                <button
                  type="button"
                  disabled={links.length >= skills.length}
                  onClick={() =>
                    L([
                      ...links,
                      {
                        skillId: skills.find(
                          (s) => !links.some((l) => Number(l.skillId) === s.id),
                        ).id,
                        level: 1,
                      },
                    ])
                  }
                >
                  <Plus size={16} /> Add skill
                </button>
              </div>
              {!skills.length && <p>Create skills in the Skills tab first.</p>}
              {links.map((l, i) => (
                <div className="d-flex gap-2 mt-2" key={i}>
                  <select
                    aria-label="Skill"
                    className="form-select"
                    value={l.skillId}
                    onChange={(e) => update(i, "skillId", e.target.value)}
                  >
                    {skills.map((s) => (
                      <option value={s.id} key={s.id}>
                        {s.name}
                      </option>
                    ))}
                  </select>
                  <select
                    aria-label="Level"
                    className="form-select level"
                    value={l.level}
                    onChange={(e) => update(i, "level", e.target.value)}
                  >
                    {[1, 2, 3, 4, 5].map((n) => (
                      <option key={n} value={n}>
                        Level {n}
                      </option>
                    ))}
                  </select>
                  <button
                    aria-label="Remove skill"
                    type="button"
                    onClick={() => L(links.filter((_, j) => i !== j))}
                  >
                    <Trash2 size={17} />
                  </button>
                </div>
              ))}
              <p className="mt-3">
                Saving replaces all skill assignments with the list shown.
              </p>
            </>
          )}
          <button className="btn btn-primary mt-4 w-100" disabled={busy}>
            {busy ? "Saving…" : action}
          </button>
        </form>
      )}
    </Dialog>
  );
}
function Workspace({ me, leave }) {
  const admin = me.role === "ROLE_ADMIN",
    [tab, T] = state(admin ? "Users" : "Projects"),
    [query, Q] = state(""),
    [item, I] = state(null),
    [error, F] = state(""),
    [busy, B] = state(false),
    [note, N] = state(""),
    [data, D] = state({ Users: [], Employees: [], Skills: [] }),
    [filter, G] = state("All");
  async function refresh() {
    B(true);
    F("");
    try {
      const [Users, Employees, Skills] = await Promise.all(
        ["/users", "/employees", "/skills"].map((p) => api(p)),
      );
      D({ Users, Employees, Skills });
    } catch (e) {
      F(e.message);
    } finally {
      B(false);
    }
  }
  useEffect(() => {
    if (admin) refresh();
  }, []);
  useEffect(() => {
    if (note) {
      const t = setTimeout(() => N(""), 3500);
      return () => clearTimeout(t);
    }
  }, [note]);
  const tabs = admin
    ? [
        ["Users", Users],
        ["Employees", BriefcaseBusiness],
        ["Skills", Tags],
      ]
    : [];
  const rows = (data[tab] || []).filter(
    (u) =>
      (u.email || u.name).toLowerCase().includes(query.trim().toLowerCase()) &&
      (filter === "All" || u.enabled === (filter === "Active")),
  );
  return (
    <div className="workspace">
      <header>
        <Logo />
        <div className="d-flex align-items-center gap-3">
          <button onClick={() => T("My account")} aria-label="My account" className="identity">
            <span className="avatar">{me.email[0]}</span>
            <span className="d-none d-md-inline">{me.email}</span>
          </button>
          <button onClick={() => leave("")} title="Sign out">
            <LogOut size={18} /> Sign out
          </button>
        </div>
      </header>
      <main className="container-xl py-5">
        <nav className="worktabs" aria-label="Workspace">
          {admin && <button aria-pressed={["Users","Employees","Skills"].includes(tab)} onClick={() => { T("Users"); Q(""); G("All"); refresh(); }}>People</button>}
          <button aria-pressed={tab === "Projects"} onClick={() => T("Projects")}>Projects</button>
          <button aria-pressed={tab === "Notifications"} onClick={() => T("Notifications")}>Notifications</button>
          <button aria-pressed={tab === "My account"} onClick={() => T("My account")}>My account</button>
        </nav>
        {tab === "Projects" ? <Projects me={me} Dialog={Dialog}/> : tab === "Notifications" ? <Activity me={me}/> : <>
        <div className="rowline mb-4">
          <div>
            <small>PROJECTFLOW / PEOPLE</small>
            <h2 className="mt-2 mb-0">
              {tab === "My account" ? "My account" : "People management"}
            </h2>
          </div>
          {admin && (
            <button
              className="btn btn-primary"
              onClick={() => I({ type: "Skill" })}
            >
              <Plus size={18} /> Add skill
            </button>
          )}
        </div>
        {admin && (
          <div className="row g-3">
            {tabs.map(([name, Icon]) => (
              <div className="col-4" key={name}>
                <button
                  className={"tile " + (tab === name ? "selected" : "")}
                  onClick={() => {
                    T(name);
                    Q("");
                    G("All");
                  }}
                >
                  <Icon />
                  <span>{name}</span>
                  <strong>{busy ? "…" : data[name].length}</strong>
                </button>
              </div>
            ))}
          </div>
        )}
        {error && (
          <div className="alert alert-danger mt-3">
            {error} <button onClick={refresh}>Retry</button>
          </div>
        )}
        {note && (
          <div role="status" className="alert alert-success mt-3">
            {note}
          </div>
        )}
        <section className="panel mt-4">
          {tab === "My account" ? (
            <>
              <h3>
                <UserRound /> {me.email}
              </h3>
              <p className="mt-3">Account ID #{me.id}</p>
              <div className="d-flex gap-3">
                <span className="pill">{role(me)}</span>
                <span className="pill green">Active</span>
              </div>
            </>
          ) : (
            <>
              <div className="rowline toolbar">
                <h3>
                  {tab === "Skills"
                    ? "Skill catalogue"
                    : tab === "Employees"
                      ? "Employee profiles"
                      : "User directory"}
                </h3>
                <div className="d-flex gap-2 align-items-center">
                  <div className="field">
                    <Search />
                    <input
                      placeholder={"Search " + tab.toLowerCase()}
                      aria-label="Search"
                      value={query}
                      onChange={(e) => Q(e.target.value)}
                    />
                  </div>
                  {tab !== "Skills" && (
                    <select
                      aria-label="Account status"
                      value={filter}
                      className="form-select w-auto"
                      onChange={(e) => G(e.target.value)}
                    >
                      <option>All</option>
                      <option>Active</option>
                      <option>Disabled</option>
                    </select>
                  )}
                  <button
                    aria-label="Refresh"
                    disabled={busy}
                    onClick={refresh}
                  >
                    <RefreshCw size={18} />
                  </button>
                </div>
              </div>
              {busy ? (
                <p>Loading…</p>
              ) : !rows.length ? (
                <p>
                  {query || filter !== "All"
                    ? "No matches. Try another search."
                    : "No " + tab.toLowerCase() + " to display."}
                </p>
              ) : tab === "Skills" ? (
                <div className="row g-3">
                  {rows.map((s) => (
                    <div className="col-sm-6 col-lg-4" key={s.id}>
                      <div className="skill">
                        <Tags size={18} />
                        {s.name}
                        <span>#{s.id}</span>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="table-responsive">
                  <table className="table align-middle">
                    <thead>
                      <tr>
                        <th>Account</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th className="text-end">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {rows.map((u) => (
                        <tr key={u.id}>
                          <td>
                            <span className="avatar">{u.email[0]}</span>
                            {u.email} <span className="muted">#{u.id}</span>
                          </td>
                          <td>
                            <span className="pill">{role(u)}</span>
                          </td>
                          <td>
                            <span
                              className={
                                "pill " + (u.enabled ? "green" : "gray")
                              }
                            >
                              {u.enabled ? "Active" : "Disabled"}
                            </span>
                          </td>
                          <td className="text-end">
                            {tab === "Employees" ? (
                              <button
                                disabled={!u.enabled}
                                onClick={() => I({ type: "Profile", user: u })}
                              >
                                <SlidersHorizontal size={15} /> Edit profile
                              </button>
                            ) : u.role === "ROLE_ADMIN" || u.id === me.id ? (
                              <span className="muted">
                                {u.id === me.id ? "You" : "Protected"}
                              </span>
                            ) : (
                              <>
                                <button
                                  onClick={() => I({ type: "Role", user: u })}
                                >
                                  Change role
                                </button>
                                <button
                                  className="ms-3"
                                  onClick={() => I({ type: "Status", user: u })}
                                >
                                  {u.enabled ? "Disable" : "Enable"}
                                </button>
                              </>
                            )}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          )}
        </section>
        </>}
      </main>
      {item && (
        <Editor
          item={item}
          skills={data.Skills}
          close={() => I(null)}
          done={(text) => {
            I(null);
            N(text);
            refresh();
          }}
        />
      )}
    </div>
  );
}
function App() {
  const [me, M] = state(null);
  const [message, F] = state("");
  const [loading, setLoading] = state(Boolean(getToken()));
  const [error, setError] = state("");
  const [attempt, setAttempt] = state(0);

  function leave(msg) {
    setToken("");
    M(null);
    F(msg);
    setError("");
    setLoading(false);
  }

  useEffect(() => {
    const expired = () =>
        leave("Your session expired or your account permissions changed. Please sign in again.");

    window.addEventListener("expired", expired);

    return () =>
      window.removeEventListener("expired", expired);
  }, []);

  useEffect(() => {
    if (!me || !getToken()) return;

    let checking = false;

    async function checkSession() {

      if (checking || !getToken()) return;

      checking = true;

      try {
        await api("/users/me");
      } catch {
        // api.js handles invalid sessions.
      } finally {
        checking = false;
      }
    }

    const timer = window.setInterval(checkSession, 15000);

    window.addEventListener("focus", checkSession);

    return () => {
      window.clearInterval(timer);
      window.removeEventListener("focus", checkSession);
    };

  }, [me]);

  useEffect(() => {
    if (!getToken()) {
      setLoading(false);
      return;
    }

    let active = true;

    setLoading(true);
    setError("");

    api("/users/me")
      .then((user) => {
        if (!active || !getToken()) return;

        M(user);
        setLoading(false);
      })
      .catch((err) => {
        if (!active) return;

        if (err.status === 401 || err.status === 403) {
          leave("Session expired. Sign in again.");
        } else {
          setError(err.message);
        }
      });

    return () => {
      active = false;
    };
  }, [attempt]);

  if (loading) {
    return (
      <div className="container text-center mt-5">
        {error ? (
          <>
            <p>{error}</p>

            <button
              className="btn btn-primary"
              onClick={() => setAttempt(n => n + 1)}
            >
              Retry connection
            </button>

            <button
              className="btn btn-secondary ms-2"
              onClick={() => leave("")}
            >
              Sign out
            </button>
          </>
        ) : (
          <h3>Restoring your session...</h3>
        )}
      </div>
    );
  }

  return me ? (
    <Workspace me={me} leave={leave} />
  ) : (
    <Login enter={M} message={message} />
  );
}
createRoot(document.getElementById("root")).render(<App />);
