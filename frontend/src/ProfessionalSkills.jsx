import React, { useEffect, useState } from "react";

import {
    BriefcaseBusiness,
    Award,
    ShieldCheck,
    RefreshCw,
    Info,
    Layers,
} from "lucide-react";

import { api } from "./api";

const proficiency = {
    1: "Fundamental",
    2: "Beginner",
    3: "Intermediate",
    4: "Advanced",
    5: "Expert",
};

export default function ProfessionalSkills({ userId }) {

    const [skills, setSkills] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [refresh, setRefresh] = useState(0);

    useEffect(() => {
        let active = true;

        setLoading(true);
        setError("");
        setSkills([]);

        api("/users/me/profile/skills")
            .then((data) => {
                if (!active) return;

                if (!Array.isArray(data)) {
                    throw new Error("Invalid skills response.");
                }

                setSkills(data);
            })
            .catch((err) => {
                if (active) {
                    setError(
                        err.message || "Unable to load skills."
                    );
                }
            })
            .finally(() => {
                if (active) {
                    setLoading(false);
                }
            });

        return () => {
            active = false;
        };

    }, [userId, refresh]);

    const advancedSkills = skills.filter(
        (skill) => skill.level >= 4
    ).length;

    const averageLevel = skills.length
        ? (
            skills.reduce(
                (sum, skill) => sum + skill.level,
                0
            ) / skills.length
        ).toFixed(1)
        : "—";

    return (
        <section className="ap-card">

            <div className="ps-header">

                <div className="ap-heading">

                    <BriefcaseBusiness size={24} />

                    <div>
                        <h3>Professional skills</h3>
                        <p>
                            View your assigned skills and
                            proficiency levels.
                        </p>
                    </div>

                </div>

                <button
                    type="button"
                    className="btn btn-outline-secondary ps-refresh"
                    disabled={loading}
                    onClick={() => setRefresh((n) => n + 1)}
                    aria-label="Refresh professional skills"
                >

                    <RefreshCw
                        size={16}
                        className={loading ? "ps-spinning" : ""}
                    />

                    {" "}Refresh

                </button>

            </div>

            {loading ? (

                <div className="ps-empty" role="status">
                    Loading your professional skills...
                </div>

            ) : error ? (

                <div className="alert alert-danger" role="alert">
                    {error}
                </div>

            ) : skills.length === 0 ? (

                <div className="ps-empty">

                    <Award size={40} />

                    <h4>No skills assigned yet</h4>

                    <p>
                        Your professional skills will appear
                        here once they are assigned by your
                        administrator.
                    </p>

                </div>

            ) : (

                <>

                    <div className="ps-stats">

                        <div className="ps-stat">

                            <Layers size={20} />

                            <strong>{skills.length}</strong>

                            <span>Total skills</span>

                        </div>

                        <div className="ps-stat">

                            <Award size={20} />

                            <strong>{advancedSkills}</strong>

                            <span>Advanced or expert</span>

                        </div>

                        <div className="ps-stat">

                            <ShieldCheck size={20} />

                            <strong>{averageLevel}/5</strong>

                            <span>Average proficiency</span>

                        </div>

                    </div>

                    <div className="ps-list">

                        {skills.map((skill) => (

                            <article
                                className="ps-skill"
                                key={skill.skillId}
                            >

                                <div className="ps-skill-heading">

                                    <strong>
                                        {skill.skillName}
                                    </strong>

                                    <span
                                        className={
                                            `ps-level ps-level-${skill.level}`
                                        }
                                    >
                                        {proficiency[skill.level]}
                                    </span>

                                </div>

                                <div
                                    className="ps-progress"
                                    role="progressbar"
                                    aria-label={`${skill.skillName} proficiency`}
                                    aria-valuemin={0}
                                    aria-valuemax={5}
                                    aria-valuenow={skill.level}
                                >

                                    {[1, 2, 3, 4, 5].map((level) => (

                                        <span
                                            key={level}
                                            className={
                                                level <= skill.level
                                                    ? "ps-segment filled"
                                                    : "ps-segment"
                                            }
                                        />

                                    ))}

                                </div>

                                <div className="ps-skill-footer">

                                    <span>
                                        Proficiency level
                                    </span>

                                    <strong>
                                        {skill.level}/5
                                    </strong>

                                </div>

                            </article>

                        ))}

                    </div>

                </>

            )}

            <div className="ps-note">

                <Info size={18} />

                <span>
                    Professional skills are managed by your
                    administrator and cannot be edited here.
                </span>

            </div>

        </section>
    );
}