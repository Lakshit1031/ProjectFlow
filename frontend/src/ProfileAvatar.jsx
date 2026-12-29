import React, {
    useState,
    useEffect,
    useRef,
} from "react";

import {
    Camera,
    Trash2,
} from "lucide-react";

import { api } from "./api";

const IMAGE_SIZE = 256;

const MAX_FILE_SIZE = 5 * 1024 * 1024;

const MAX_IMAGE_SIZE = 128 * 1024;

async function prepareImage(file) {

    if (!["image/jpeg", "image/png"].includes(file.type)) {

        throw Error(
            "Please select a JPG or PNG image."
        );
    }

    if (file.size > MAX_FILE_SIZE) {

        throw Error(
            "Original image must not exceed 5 MB."
        );
    }

    const bitmap = await createImageBitmap(file);

    try {

        const canvas = document.createElement("canvas");

        canvas.width = IMAGE_SIZE;

        canvas.height = IMAGE_SIZE;

        const context = canvas.getContext("2d");

        if (!context) {

            throw Error("Image processing is unavailable.");
        }

        const cropSize = Math.min(
            bitmap.width,
            bitmap.height
        );

        const cropX =
            (bitmap.width - cropSize) / 2;

        const cropY =
            (bitmap.height - cropSize) / 2;

        context.fillStyle = "#ffffff";

        context.fillRect(
            0,
            0,
            IMAGE_SIZE,
            IMAGE_SIZE
        );

        context.drawImage(

            bitmap,

            cropX,
            cropY,

            cropSize,
            cropSize,

            0,
            0,

            IMAGE_SIZE,
            IMAGE_SIZE

        );

        const dataUrl = canvas.toDataURL(
            "image/jpeg",
            0.85
        );

        if (!dataUrl.startsWith("data:image/jpeg;base64,")) {

            throw Error("Could not prepare JPEG image.");
        }

        const base64 = dataUrl.split(",")[1];

        if (atob(base64).length > MAX_IMAGE_SIZE) {

            throw Error("Processed image exceeds 128 KB.");
        }

        return base64;

    } finally {

        bitmap.close();

    }
}

export default function ProfileAvatar({
                                          initials,
                                          userId,
                                      }) {

    const [image, setImage] = useState(null);

    const [busy, setBusy] = useState(false);

    const [error, setError] = useState("");

    const [loading, setLoading] = useState(true);

    const input = useRef(null);

    useEffect(() => {

        let active = true;

        setLoading(true);
        setError("");
        setImage(null);

        api("/users/me/avatar")

            .then((data) => {

                if (active) {

                    setImage(data.image);

                }

            })

            .catch((err) => {

                if (active) {

                    setError(err.message);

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

    }, [userId]);

    async function upload(event) {

        const file = event.target.files?.[0];

        event.target.value = "";

        if (!file) return;

        setBusy(true);

        setError("");

        try {

            const prepared = await prepareImage(file);

            const data = await api(
                "/users/me/avatar",
                "PUT",
                {
                    image: prepared,
                }
            );

            setImage(data.image);

        } catch (err) {

            setError(err.message);

        } finally {

            setBusy(false);

        }
    }

    async function remove() {

        setBusy(true);

        setError("");

        try {

            await api(
                "/users/me/avatar",
                "DELETE"
            );

            setImage(null);

        } catch (err) {

            setError(err.message);

        } finally {

            setBusy(false);

        }
    }

    return (

        <div className="ap-avatar-wrapper">

            <div className="ap-avatar-container">

                <div className="ap-avatar">

                    {image ? (

                        <img

                            src={image}

                            alt="Your profile picture"

                            className="ap-avatar-image"

                        />

                    ) : (

                        <span>{initials}</span>

                    )}

                </div>

                <button

                    type="button"

                    className="ap-camera-button"

                    title="Change profile picture"

                    aria-label="Change profile picture"

                    disabled={busy || loading}

                    onClick={() =>
                        input.current?.click()
                    }

                >

                    <Camera size={17} />

                </button>

                <input

                    ref={input}

                    type="file"

                    accept="image/jpeg,image/png"

                    hidden

                    disabled={busy || loading}

                    onChange={upload}

                />

            </div>

            {busy && (

                <small role="status">

                    Updating photo...

                </small>

            )}

            {image && !busy && (

                <button

                    type="button"

                    className="ap-remove-avatar"

                    onClick={remove}

                >

                    <Trash2 size={13} />

                    {" "}Remove

                </button>

            )}

            {error && (

                <small

                    className="text-danger"

                    role="alert"

                >

                    {error}

                </small>

            )}

        </div>
    );
}