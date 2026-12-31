import React, { useState } from "react";

import {
    ShieldCheck,
    LockKeyhole,
    Eye,
    EyeOff,
    Info,
} from "lucide-react";

import { api } from "./api";

export default function ChangePassword({ onSuccess }) {

    const [currentPassword, setCurrentPassword] =
        useState("");

    const [newPassword, setNewPassword] =
        useState("");

    const [confirmPassword, setConfirmPassword] =
        useState("");

    const [show, setShow] = useState(false);

    const [busy, setBusy] = useState(false);

    const [error, setError] = useState("");

    async function submit(event) {

        event.preventDefault();

        setError("");

        if (newPassword.length < 8) {

            setError(
                "New password must contain at least 8 characters."
            );

            return;
        }

        if (
            new TextEncoder().encode(newPassword).length > 72
        ) {

            setError(
                "New password must not exceed 72 UTF-8 bytes."
            );

            return;
        }

        if (newPassword !== confirmPassword) {

            setError(
                "New password and confirmation do not match."
            );

            return;
        }

        if (currentPassword === newPassword) {

            setError(
                "New password must be different from your current password."
            );

            return;
        }

        setBusy(true);

        try {

            await api(
                "/users/me/password",
                "PUT",
                {
                    currentPassword,
                    newPassword,
                }
            );

            setCurrentPassword("");
            setNewPassword("");
            setConfirmPassword("");

            onSuccess();

        } catch (err) {

            setError(err.message);

        } finally {

            setBusy(false);

        }
    }

    function reset() {

        setCurrentPassword("");
        setNewPassword("");
        setConfirmPassword("");
        setError("");
        setShow(false);

    }

    return (

        <section className="ap-card">

            <div className="ap-heading">

                <ShieldCheck size={25} />

                <div>

                    <h3>Account security</h3>

                    <p>
                        Change your password to keep your
                        account secure.
                    </p>

                </div>

            </div>

            {error && (

                <div
                    className="alert alert-danger"
                    role="alert"
                >

                    {error}

                </div>

            )}

            <form onSubmit={submit}>

                <div className="ap-grid">

                    <div className="ap-field ap-full-width">

                        <label htmlFor="current-password">

                            <LockKeyhole size={16} />

                            Current password

                        </label>

                        <input

                            id="current-password"

                            className="form-control"

                            type={show ? "text" : "password"}

                            autoComplete="current-password"

                            required

                            maxLength={72}

                            disabled={busy}

                            value={currentPassword}

                            onChange={(event) =>
                                setCurrentPassword(
                                    event.target.value
                                )
                            }

                            placeholder="Enter current password"

                        />

                    </div>

                    <div className="ap-field">

                        <label htmlFor="new-password">

                            <LockKeyhole size={16} />

                            New password

                        </label>

                        <input

                            id="new-password"

                            className="form-control"

                            type={show ? "text" : "password"}

                            autoComplete="new-password"

                            required

                            minLength={8}

                            maxLength={64}

                            disabled={busy}

                            value={newPassword}

                            onChange={(event) =>
                                setNewPassword(
                                    event.target.value
                                )
                            }

                            placeholder="Minimum 8 characters"

                        />

                    </div>

                    <div className="ap-field">

                        <label htmlFor="confirm-password">

                            <LockKeyhole size={16} />

                            Confirm new password

                        </label>

                        <input

                            id="confirm-password"

                            className="form-control"

                            type={show ? "text" : "password"}

                            autoComplete="new-password"

                            required

                            minLength={8}

                            maxLength={64}

                            disabled={busy}

                            value={confirmPassword}

                            onChange={(event) =>
                                setConfirmPassword(
                                    event.target.value
                                )
                            }

                            placeholder="Re-enter new password"

                        />

                    </div>

                </div>

                <button

                    type="button"

                    className="btn btn-link mt-3 px-0"

                    aria-pressed={show}

                    onClick={() => setShow(!show)}

                >

                    {show
                        ? <EyeOff size={18} />
                        : <Eye size={18} />}

                    {" "}

                    {show
                        ? "Hide passwords"
                        : "Show passwords"}

                </button>

                <div className="ap-password-notice">

                    <Info size={20} />

                    <span>

            Changing your password will invalidate
            your existing sessions. You will need to
            sign in again on all devices.

          </span>

                </div>

                <div className="ap-actions">

                    <button

                        type="button"

                        className="btn btn-outline-secondary"

                        disabled={busy}

                        onClick={reset}

                    >

                        Clear

                    </button>

                    <button

                        type="submit"

                        className="btn btn-primary"

                        disabled={
                            busy ||
                            !currentPassword ||
                            !newPassword ||
                            !confirmPassword
                        }

                    >

                        <LockKeyhole size={16} />

                        {" "}

                        {busy
                            ? "Updating..."
                            : "Update password"}

                    </button>

                </div>

            </form>

        </section>
    );
}