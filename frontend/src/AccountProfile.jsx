import React, { useEffect, useState } from "react";

import {
    UserRound,
    Mail,
    Phone,
    MapPin,
    BriefcaseBusiness,
    Building2,
    ShieldCheck,
    Pencil,
    Save,
    X,
    Clock,
    CheckCircle2,
} from "lucide-react";

import { api } from "./api";
import ChangePassword from "./ChangePassword";
import ProfileAvatar from "./ProfileAvatar";
import ProfessionalSkills from "./ProfessionalSkills";
import "./account-profile.css";

const emptyProfile = {
    fullName: "",
    phone: "",
    location: "",
    department: "",
    designation: "",
    bio: "",
    experienceYears: "",
};

const fields = [
    {
        key: "fullName",
        label: "Full name",
        icon: UserRound,
        placeholder: "Enter your full name",
        maxLength: 100,
    },
    {
        key: "phone",
        label: "Phone number",
        icon: Phone,
        placeholder: "Enter your phone number",
        maxLength: 20,
        type: "tel",
    },
    {
        key: "location",
        label: "Location",
        icon: MapPin,
        placeholder: "City, Country",
        maxLength: 100,
    },
    {
        key: "department",
        label: "Department",
        icon: Building2,
        placeholder: "e.g. Engineering",
        maxLength: 100,
    },
    {
        key: "designation",
        label: "Designation",
        icon: BriefcaseBusiness,
        placeholder: "e.g. Software Developer",
        maxLength: 100,
    },
    {
        key: "experienceYears",
        label: "Years of experience",
        icon: Clock,
        placeholder: "0",
        type: "number",
    },
];

function normalize(data) {
    return Object.fromEntries(
        Object.keys(emptyProfile).map((key) => [
            key,
            data?.[key] ?? "",
        ])
    );
}

export default function AccountProfile({ me, leave }) {
    const [profile, setProfile] = useState(emptyProfile);
    const [draft, setDraft] = useState(emptyProfile);

    const [editing, setEditing] = useState(false);
    const [loading, setLoading] = useState(true);
    const [saving, setSaving] = useState(false);

    const [error, setError] = useState("");
    const [success, setSuccess] = useState("");
    const [attempt, setAttempt] = useState(0);

    useEffect(() => {
        let active = true;

        setLoading(true);
        setError("");

        api("/users/me/profile")
            .then((data) => {
                if (!active) return;

                const result = normalize(data);

                setProfile(result);
                setDraft(result);
            })
            .catch((err) => {
                if (active) setError(err.message);
            })
            .finally(() => {
                if (active) setLoading(false);
            });

        return () => {
            active = false;
        };
    }, [me.id, attempt]);

    const displayName =
        profile.fullName.trim() || me.email;

    const initials = profile.fullName.trim()
        ? profile.fullName
            .trim()
            .split(/\s+/)
            .slice(0, 2)
            .map((word) => word[0].toUpperCase())
            .join("")
        : me.email.slice(0, 2).toUpperCase();

    const userRole = me.role
        .replace("ROLE_", "")
        .toLowerCase();

    const completed = Object.values(profile).filter(
        (value) => String(value).trim() !== ""
    ).length;

    const completion = Math.round(
        (completed / Object.keys(emptyProfile).length) * 100
    );

    function change(key, value) {
        setDraft((previous) => ({
            ...previous,
            [key]: value,
        }));
    }

    function startEditing() {
        setDraft({ ...profile });
        setEditing(true);
        setError("");
        setSuccess("");
    }

    function cancelEditing() {
        setDraft({ ...profile });
        setEditing(false);
        setError("");
    }

    async function submit(event) {
        event.preventDefault();

        setSaving(true);
        setError("");
        setSuccess("");

        try {
            const payload = {
                ...draft,

                experienceYears:
                    draft.experienceYears === ""
                        ? null
                        : Number(draft.experienceYears),
            };

            const result = await api(
                "/users/me/profile",
                "PUT",
                payload
            );

            const updated = normalize(result);

            setProfile(updated);
            setDraft(updated);
            setEditing(false);
            setSuccess("Your profile has been updated.");
        } catch (err) {
            setError(err.message);
        } finally {
            setSaving(false);
        }
    }

    if (loading) {
        return (
            <div className="ap-card">
                <p role="status">Loading your profile...</p>
            </div>
        );
    }

    if (error && !editing) {
        return (
            <div className="ap-card">
                <div className="alert alert-danger">
                    {error}
                </div>

                <button
                    className="btn btn-primary"
                    onClick={() => setAttempt((n) => n + 1)}
                >
                    Retry
                </button>
            </div>
        );
    }

    return (
        <div className="account-profile">

            {/* Profile overview */}

            <section className="ap-card ap-hero">

                <div className="ap-identity">

                    <ProfileAvatar
                        initials={initials}
                        userId={me.id}
                    />

                    <div className="ap-identity-text">

                        <h2>{displayName}</h2>

                        <p>{me.email}</p>

                        <div className="ap-badges">

              <span className="ap-role">
                {userRole}
              </span>

                            <span className="ap-active">
                <CheckCircle2 size={14} />
                                {me.enabled ? "Active" : "Disabled"}
              </span>

                        </div>

                    </div>

                    {!editing && (
                        <button
                            className="btn btn-primary"
                            onClick={startEditing}
                        >
                            <Pencil size={16} />
                            {" "}Edit profile
                        </button>
                    )}

                </div>

                <div className="ap-completion">

                    <div className="ap-completion-label">
                        <span>Profile completion</span>
                        <strong>{completion}%</strong>
                    </div>

                    <div
                        className="ap-progress"
                        role="progressbar"
                        aria-label="Profile completion"
                        aria-valuenow={completion}
                        aria-valuemin={0}
                        aria-valuemax={100}
                    >
                        <div
                            style={{ width: `${completion}%` }}
                        />
                    </div>

                </div>

            </section>

            {success && (
                <div
                    className="alert alert-success"
                    role="status"
                >
                    {success}
                </div>
            )}

            {editing && error && (
                <div
                    className="alert alert-danger"
                    role="alert"
                >
                    {error}
                </div>
            )}

            {/* Personal information */}

            <form onSubmit={submit}>

                <section className="ap-card">

                    <div className="ap-heading">

                        <UserRound size={24} />

                        <div>

                            <h3>Personal information</h3>

                            <p>
                                Manage your personal and
                                professional details.
                            </p>

                        </div>

                    </div>

                    <div className="ap-grid">

                        {fields.map((field) => {

                            const Icon = field.icon;

                            return (
                                <div
                                    className="ap-field"
                                    key={field.key}
                                >

                                    <label htmlFor={`ap-${field.key}`}>
                                        <Icon size={16} />
                                        {field.label}
                                    </label>

                                    <input
                                        id={`ap-${field.key}`}
                                        className="form-control"
                                        type={field.type || "text"}
                                        maxLength={field.maxLength}
                                        min={
                                            field.type === "number"
                                                ? 0
                                                : undefined
                                        }
                                        max={
                                            field.type === "number"
                                                ? 70
                                                : undefined
                                        }
                                        step={
                                            field.type === "number"
                                                ? 1
                                                : undefined
                                        }
                                        value={draft[field.key]}
                                        placeholder={
                                            editing
                                                ? field.placeholder
                                                : "Not provided"
                                        }
                                        readOnly={!editing}
                                        disabled={saving}
                                        onChange={(event) =>
                                            change(
                                                field.key,
                                                event.target.value
                                            )
                                        }
                                    />

                                </div>
                            );
                        })}

                        <div className="ap-field ap-full-width">

                            <label htmlFor="ap-bio">
                                About me
                            </label>

                            <textarea
                                id="ap-bio"
                                className="form-control"
                                rows={4}
                                maxLength={500}
                                value={draft.bio}
                                readOnly={!editing}
                                disabled={saving}
                                placeholder={
                                    editing
                                        ? "Tell us about yourself..."
                                        : "No biography added yet."
                                }
                                onChange={(event) =>
                                    change("bio", event.target.value)
                                }
                            />

                            {editing && (
                                <small className="ap-counter">
                                    {draft.bio.length}/500 characters
                                </small>
                            )}

                        </div>

                    </div>

                    {editing && (
                        <div className="ap-actions">

                            <button
                                type="button"
                                className="btn btn-outline-secondary"
                                disabled={saving}
                                onClick={cancelEditing}
                            >
                                <X size={16} />
                                {" "}Cancel
                            </button>

                            <button
                                type="submit"
                                className="btn btn-primary"
                                disabled={saving}
                            >
                                <Save size={16} />
                                {" "}
                                {saving
                                    ? "Saving..."
                                    : "Save changes"}
                            </button>

                        </div>
                    )}

                </section>

            </form>

            {/* Professional skills */}

            {me.role === "ROLE_EMPLOYEE" && (
                <ProfessionalSkills
                    key={me.id}
                    userId={me.id}
                />
            )}

            {/* Account information */}

            <section className="ap-card">

                <div className="ap-heading">

                    <ShieldCheck size={24} />

                    <div>

                        <h3>Account information</h3>

                        <p>
                            Your account identity and
                            assigned permissions.
                        </p>

                    </div>

                </div>

                <div className="ap-grid">

                    <div className="ap-field">

                        <label>
                            <Mail size={16} />
                            Email address
                        </label>

                        <input
                            className="form-control"
                            value={me.email}
                            readOnly
                            aria-label="Email address"
                        />

                    </div>

                    <div className="ap-field">

                        <label>Account ID</label>

                        <input
                            className="form-control"
                            value={`#${me.id}`}
                            readOnly
                            aria-label="Account ID"
                        />

                    </div>

                    <div className="ap-field">

                        <label>Assigned role</label>

                        <input
                            className="form-control"
                            value={
                                userRole.charAt(0).toUpperCase() +
                                userRole.slice(1)
                            }
                            readOnly
                            aria-label="Assigned role"
                        />

                    </div>

                    <div className="ap-field">

                        <label>Account status</label>

                        <input
                            className="form-control"
                            value={
                                me.enabled ? "Active" : "Disabled"
                            }
                            readOnly
                            aria-label="Account status"
                        />

                    </div>

                </div>

                <p className="ap-security-note">
                    Your assigned role and account status
                    can only be managed through authorized
                    administrative operations.
                </p>

            </section>

            <ChangePassword
                onSuccess={() =>
                    leave(
                        "Password updated. Sign in with your new password."
                    )
                }
            />

        </div>
    );
}