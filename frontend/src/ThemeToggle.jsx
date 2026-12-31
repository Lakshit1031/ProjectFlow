import React from "react";

import {
    Sun,
    Moon,
    Monitor,
} from "lucide-react";

import { useTheme } from "./ThemeProvider";

import "./theme.css";

export default function ThemeToggle() {

    const { theme, setTheme } = useTheme();

    const Icon =
        theme === "dark"
            ? Moon
            : theme === "light"
                ? Sun
                : Monitor;

    return (

        <div className="pf-theme-toggle">

            <Icon
                size={18}
                aria-hidden="true"
            />

            <select
                className="pf-theme-select"
                aria-label="Application theme"
                title="Change application theme"
                value={theme}
                onChange={(event) =>
                    setTheme(event.target.value)
                }
            >

                <option value="light">
                    Light
                </option>

                <option value="dark">
                    Dark
                </option>

                <option value="system">
                    System
                </option>

            </select>

        </div>

    );
}