import React from "react";

import {
    Layers,
    ArrowRight,
    FolderKanban,
    UsersRound,
    Wallet,
    ChartNoAxesCombined,
    Bell,
    ShieldCheck,
    LayoutDashboard,
    CheckCircle2,
    Clock,
    Circle,
    BriefcaseBusiness,
    UserRound,
    Sparkles,
} from "lucide-react";

import ThemeToggle from "./ThemeToggle";
import "./landing.css";

const features = [
    {
        icon: FolderKanban,
        title: "Project & task management",
        description:
            "Organize projects, assign responsibilities, set deadlines and track progress with an intuitive Kanban board.",
    },
    {
        icon: UsersRound,
        title: "Team collaboration",
        description:
            "Manage employees, professional skills, project assignments and team capacity from one workspace.",
    },
    {
        icon: Wallet,
        title: "Resources & budget",
        description:
            "Estimate project costs, allocate budgets and manage expense approvals with greater visibility.",
    },
    {
        icon: ChartNoAxesCombined,
        title: "Analytics & reporting",
        description:
            "Understand project progress, monitor budget utilization and export reports in CSV format.",
    },
    {
        icon: Bell,
        title: "Smart notifications",
        description:
            "Stay informed about task assignments, review outcomes and expense approval decisions.",
    },
    {
        icon: ShieldCheck,
        title: "Role-based access",
        description:
            "Give administrators, managers and employees access to the tools relevant to their responsibilities.",
    },
];

const roles = [
    {
        icon: ShieldCheck,
        name: "Administrator",
        description:
            "Manage users, account permissions, employee profiles and professional skills.",
    },
    {
        icon: BriefcaseBusiness,
        name: "Manager",
        description:
            "Create projects, assign tasks, manage resources and monitor project budgets.",
    },
    {
        icon: UserRound,
        name: "Employee",
        description:
            "Manage assigned tasks, submit expenses, view notifications and maintain your personal profile.",
    },
];

const previewColumns = [
    {
        title: "To do",
        status: "todo",
        icon: Circle,
        tasks: [
            "Requirements analysis",
            "UI planning",
        ],
    },
    {
        title: "In progress",
        status: "progress",
        icon: Clock,
        tasks: [
            "API integration",
            "Dashboard development",
        ],
    },
    {
        title: "Done",
        status: "done",
        icon: CheckCircle2,
        tasks: [
            "Database setup",
            "Authentication",
        ],
    },
];

function LandingLogo() {
    return (
        <div className="lp-logo">
            <span className="lp-logo-icon">
                <Layers size={22} />
            </span>

            <span>ProjectFlow</span>
        </div>
    );
}

function DashboardPreview() {
    return (
        <div className="lp-preview">

            <div className="lp-preview-header">

                <div className="lp-preview-title">
                    <LayoutDashboard size={20} />
                    <strong>Project overview</strong>
                </div>

                <span className="lp-preview-label">
                    Product preview
                </span>

            </div>

            <div className="lp-preview-stats">

                <div className="lp-preview-stat">
                    <span>Total projects</span>
                    <strong>12</strong>
                </div>

                <div className="lp-preview-stat">
                    <span>Active tasks</span>
                    <strong>24</strong>
                </div>

                <div className="lp-preview-stat">
                    <span>Completion</span>
                    <strong>75%</strong>
                </div>

            </div>

            <div className="lp-preview-progress">

                <div>
                    <span>Overall progress</span>
                    <strong>75%</strong>
                </div>

                <div className="lp-preview-track">
                    <span />
                </div>

            </div>

            <div className="lp-preview-board">

                {previewColumns.map((column) => {

                    const Icon = column.icon;

                    return (
                        <div
                            className={
                                `lp-preview-column ${column.status}`
                            }
                            key={column.title}
                        >

                            <div className="lp-preview-column-title">
                                <Icon size={14} />
                                {column.title}
                            </div>

                            {column.tasks.map((task) => (
                                <div
                                    className="lp-preview-task"
                                    key={task}
                                >
                                    {task}
                                </div>
                            ))}

                        </div>
                    );
                })}

            </div>

        </div>
    );
}

export default function LandingPage({
                                        onLogin,
                                        onRegister,
                                    }) {
    return (
        <div className="pf-landing" id="lp-top">

            {/* Navigation */}

            <header className="lp-header">

                <div className="lp-container lp-navigation">

                    <a
                        className="lp-brand-link"
                        href="#lp-top"
                        aria-label="ProjectFlow home"
                    >
                        <LandingLogo />
                    </a>

                    <nav
                        className="lp-nav-links"
                        aria-label="Landing page navigation"
                    >
                        <a href="#lp-features">
                            Features
                        </a>

                        <a href="#lp-roles">
                            Roles
                        </a>
                    </nav>

                    <div className="lp-nav-actions">

                        <ThemeToggle />

                        <button
                            type="button"
                            className="lp-signin"
                            onClick={onLogin}
                        >
                            Sign in
                        </button>

                        <button
                            type="button"
                            className="btn btn-primary lp-nav-cta"
                            onClick={onRegister}
                        >
                            Get started
                            <ArrowRight size={16} />
                        </button>

                    </div>

                </div>

            </header>

            <main>

                {/* Hero section */}

                <section className="lp-hero">

                    <div
                        className="lp-glow lp-glow-one"
                        aria-hidden="true"
                    />

                    <div
                        className="lp-glow lp-glow-two"
                        aria-hidden="true"
                    />

                    <div className="lp-container lp-hero-grid">

                        <div className="lp-hero-content">

                            <div className="lp-eyebrow">
                                <Sparkles size={16} />
                                Your all-in-one project workspace
                            </div>

                            <h1>
                                Great projects
                                <br />
                                start here.
                                <span>
                                    Plan. Collaborate. Deliver.
                                </span>
                            </h1>

                            <p className="lp-hero-description">
                                Bring your people, projects,
                                tasks and budgets together in
                                one powerful workspace built
                                for modern teams.
                            </p>

                            <div className="lp-hero-actions">

                                <button
                                    type="button"
                                    className="btn btn-primary lp-primary-cta"
                                    onClick={onRegister}
                                >
                                    Get started
                                    <ArrowRight size={20} />
                                </button>

                                <a
                                    href="#lp-features"
                                    className="btn btn-outline-secondary lp-secondary-cta"
                                >
                                    Explore features
                                </a>

                            </div>

                            <div className="lp-hero-benefits">

                                <span>
                                    <CheckCircle2 size={16} />
                                    Role-based workspace
                                </span>

                                <span>
                                    <CheckCircle2 size={16} />
                                    Real-time project tracking
                                </span>

                            </div>

                        </div>

                        <DashboardPreview />

                    </div>

                </section>

                {/* Product features */}

                <section
                    className="lp-section"
                    id="lp-features"
                >

                    <div className="lp-container">

                        <div className="lp-section-heading">

                            <h2>
                                Everything your team needs.
                            </h2>

                            <p>
                                From project planning to
                                delivery, keep your work
                                organized in one place.
                            </p>

                        </div>

                        <div className="lp-feature-grid">

                            {features.map((feature) => {

                                const Icon = feature.icon;

                                return (
                                    <article
                                        className="lp-feature-card"
                                        key={feature.title}
                                    >

                                        <div className="lp-feature-icon">
                                            <Icon size={25} />
                                        </div>

                                        <h3>
                                            {feature.title}
                                        </h3>

                                        <p>
                                            {feature.description}
                                        </p>

                                    </article>
                                );
                            })}

                        </div>

                    </div>

                </section>

                {/* User roles */}

                <section
                    className="lp-section lp-roles-section"
                    id="lp-roles"
                >

                    <div className="lp-container">

                        <div className="lp-section-heading">

                            <h2>
                                The right workspace for everyone.
                            </h2>

                            <p>
                                Three distinct roles, one
                                connected project management
                                platform.
                            </p>

                        </div>

                        <div className="lp-role-grid">

                            {roles.map((role) => {

                                const Icon = role.icon;

                                return (
                                    <article
                                        className="lp-role-card"
                                        key={role.name}
                                    >

                                        <div className="lp-feature-icon">
                                            <Icon size={25} />
                                        </div>

                                        <h3>
                                            {role.name}
                                        </h3>

                                        <p>
                                            {role.description}
                                        </p>

                                    </article>
                                );
                            })}

                        </div>

                    </div>

                </section>

                {/* Final call to action */}

                <section className="lp-section">

                    <div className="lp-container">

                        <div className="lp-cta-panel">

                            <Layers size={42} />

                            <h2>
                                Ready to get your projects flowing?
                            </h2>

                            <p>
                                Create an account and start
                                working with ProjectFlow.
                            </p>

                            <button
                                type="button"
                                className="lp-final-button"
                                onClick={onRegister}
                            >
                                Create your account
                                <ArrowRight size={20} />
                            </button>

                        </div>

                    </div>

                </section>

            </main>

            {/* Footer */}

            <footer className="lp-footer">

                <div className="lp-container lp-footer-content">

                    <div>

                        <LandingLogo />

                        <p>
                            Project and resource management,
                            made simpler.
                        </p>

                    </div>

                    <nav
                        className="lp-footer-links"
                        aria-label="Footer navigation"
                    >

                        <a href="#lp-features">
                            Features
                        </a>

                        <a href="#lp-roles">
                            Roles
                        </a>

                        <button
                            type="button"
                            onClick={onLogin}
                        >
                            Sign in
                        </button>

                    </nav>

                </div>

                <div className="lp-container lp-copyright">
                    © {new Date().getFullYear()} ProjectFlow.
                    All rights reserved.
                </div>

            </footer>

        </div>
    );
}