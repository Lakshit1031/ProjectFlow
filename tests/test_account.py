"""
Account management integration tests.

Run only in the isolated GitHub Actions CI environment.
"""

import json
import os
import time
import uuid
import subprocess
import tempfile
import urllib.request
import urllib.error

from pathlib import Path


if os.environ.get("GITHUB_ACTIONS") != "true":
    raise SystemExit(
        "This test must run inside GitHub Actions CI."
    )


BASE = "http://127.0.0.1:8080/api/v1"

OPENER = urllib.request.build_opener(
    urllib.request.ProxyHandler({})
)


def request(
    path,
    method="GET",
    body=None,
    token=None,
    expected=200
):
    headers = {
        "Content-Type": "application/json",
        "Accept": "application/json"
    }

    if token:
        headers["Authorization"] = "Bearer " + token

    req = urllib.request.Request(
        BASE + path,
        data=(
            json.dumps(body).encode()
            if body is not None
            else None
        ),
        headers=headers,
        method=method
    )

    try:
        with OPENER.open(req, timeout=20) as response:
            status = response.status
            raw = response.read()

    except urllib.error.HTTPError as error:
        status = error.code
        raw = error.read()

    allowed = (
        expected
        if isinstance(expected, tuple)
        else (expected,)
    )

    if status not in allowed:
        raise AssertionError(
            f"{method} {path}: "
            f"expected {allowed}, received {status}"
        )

    print(
        f"Passed: {method} {path} -> {status}",
        flush=True
    )

    if raw and 200 <= status < 300:
        return json.loads(raw)

    return None


def login(email, password, expected=200):
    result = request(
        "/auth/login",
        "POST",
        {
            "email": email,
            "password": password
        },
        expected=expected
    )

    return result["token"] if result else None


def avatar_fixtures():
    """
    Generate two original 256x256 JPEG test images
    using the Java runtime already installed by CI.
    """

    source = """
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;

class AvatarFixture {

    public static void main(String[] args) throws Exception {

        for (Color color : new Color[] {
                new Color(92, 55, 180),
                new Color(18, 140, 120)
        }) {
            BufferedImage image = new BufferedImage(
                256,
                256,
                BufferedImage.TYPE_INT_RGB
            );

            Graphics2D graphics = image.createGraphics();

            graphics.setColor(color);
            graphics.fillRect(0, 0, 256, 256);
            graphics.dispose();

            ByteArrayOutputStream output =
                new ByteArrayOutputStream();

            if (!ImageIO.write(image, "jpeg", output)) {
                throw new IllegalStateException(
                    "JPEG encoder unavailable"
                );
            }

            System.out.println(
                Base64.getEncoder().encodeToString(
                    output.toByteArray()
                )
            );
        }
    }
}
"""

    with tempfile.TemporaryDirectory() as directory:
        file = Path(directory) / "AvatarFixture.java"

        file.write_text(source, encoding="utf-8")

        result = subprocess.run(
            ["java", str(file)],
            check=True,
            capture_output=True,
            text=True
        )

        images = result.stdout.strip().splitlines()

        assert len(images) == 2

        return images


def main():

    print(
        "\n=== ACCOUNT MANAGEMENT TESTS ===\n",
        flush=True
    )

    suffix = uuid.uuid4().hex[:10]

    employee_email = (
        f"account-test-{suffix}@example.org"
    )

    other_email = (
        f"account-other-{suffix}@example.org"
    )

    short_email = (
        f"short-password-{suffix}@example.org"
    )

    old_password = "Flow123!"
    new_password = "FlowNew456!"

    # ==========================================
    # Registration and password validation
    # ==========================================

    request(
        "/auth/register",
        "POST",
        {
            "email": short_email,
            "password": "Flow123"
        },
        expected=400
    )

    request(
        "/auth/register",
        "POST",
        {
            "email": employee_email,
            "password": old_password
        },
        expected=201
    )

    request(
        "/auth/register",
        "POST",
        {
            "email": other_email,
            "password": old_password
        },
        expected=201
    )

    employee = login(
        employee_email,
        old_password
    )

    other = login(
        other_email,
        old_password
    )

    admin = login(
        "admin@example.org",
        "test-only-pass123"
    )

    identity = request(
        "/users/me",
        token=employee
    )

    employee_id = identity["id"]

    assert identity["role"] == "ROLE_EMPLOYEE"

    # ==========================================
    # Unauthenticated access
    # ==========================================

    for path in [
        "/users/me/profile",
        "/users/me/avatar",
        "/users/me/profile/skills"
    ]:
        request(path, expected=401)

    # ==========================================
    # Personal profile
    # ==========================================

    profile = {
        "fullName": "ProjectFlow CI Employee",
        "phone": "1234567890",
        "location": "Ghaziabad",
        "department": "Engineering",
        "designation": "Java Developer",
        "bio": "Automated account regression test.",
        "experienceYears": 2
    }

    request(
        "/users/me/profile",
        "PUT",
        profile,
        token=employee
    )

    saved_profile = request(
        "/users/me/profile",
        token=employee
    )

    for key, value in profile.items():
        assert saved_profile[key] == value, key

    other_profile = request(
        "/users/me/profile",
        token=other
    )

    assert not other_profile.get("fullName")

    print("Passed: Personal profile isolation")

    # ==========================================
    # Professional skills
    # ==========================================

    assert request(
        "/users/me/profile/skills",
        token=employee
    ) == []

    assigned = []

    skill_names = [
        "Java",
        "Spring Boot",
        "React",
        "MySQL"
    ]

    for index, name in enumerate(skill_names):

        skill = request(
            "/skills",
            "POST",
            {
                "name": f"CI {name} {suffix}"
            },
            token=admin,
            expected=201
        )

        assigned.append({
            "skillId": skill["id"],
            "level": index + 1
        })

    employee_profile = {
        "hourlyRate": 500,
        "weeklyCapacityHours": 40,
        "skills": assigned
    }

    request(
        f"/employees/{employee_id}/profile",
        "PATCH",
        employee_profile,
        token=admin
    )

    result = request(
        "/users/me/profile/skills",
        token=employee
    )

    assert len(result) == 4

    actual_levels = {
        skill["skillId"]: skill["level"]
        for skill in result
    }

    expected_levels = {
        skill["skillId"]: skill["level"]
        for skill in assigned
    }

    assert actual_levels == expected_levels

    assert request(
        "/users/me/profile/skills",
        token=other
    ) == []

    request(
        f"/employees/{employee_id}/profile",
        "PATCH",
        employee_profile,
        token=employee,
        expected=403
    )

    print("Passed: Four skills assigned correctly")
    print("Passed: Employee skills are isolated")
    print("Passed: Unauthorized skill editing blocked")

    # ==========================================
    # Profile avatar
    # ==========================================

    first_image, second_image = avatar_fixtures()

    avatar_path = "/users/me/avatar"

    assert request(
        avatar_path,
        token=employee
    )["image"] is None

    request(
        avatar_path,
        "PUT",
        {"image": "not-valid-base64!!!"},
        token=employee,
        expected=400
    )

    first_avatar = request(
        avatar_path,
        "PUT",
        {"image": first_image},
        token=employee
    )["image"]

    assert first_avatar.startswith(
        "data:image/jpeg;base64,"
    )

    assert request(
        avatar_path,
        token=employee
    )["image"] == first_avatar

    assert request(
        avatar_path,
        token=other
    )["image"] is None

    second_avatar = request(
        avatar_path,
        "PUT",
        {"image": second_image},
        token=employee
    )["image"]

    assert second_avatar != first_avatar

    assert request(
        avatar_path,
        token=employee
    )["image"] == second_avatar

    print("Passed: Avatar upload and replacement")
    print("Passed: Avatar isolation")

    # ==========================================
    # Password management
    # ==========================================

    password_path = "/users/me/password"

    request(
        password_path,
        "PUT",
        {
            "currentPassword": "WrongPassword!",
            "newPassword": new_password
        },
        token=employee,
        expected=(400, 403)
    )

    # Incorrect password must not invalidate
    # the existing authenticated session.

    request(
        "/users/me",
        token=employee
    )

    request(
        password_path,
        "PUT",
        {
            "currentPassword": old_password,
            "newPassword": "1234567"
        },
        token=employee,
        expected=400
    )

    request(
        password_path,
        "PUT",
        {
            "currentPassword": old_password,
            "newPassword": old_password
        },
        token=employee,
        expected=(400, 409)
    )

    # Obtain another session before changing password.

    time.sleep(1.2)

    second_session = login(
        employee_email,
        old_password
    )

    request(
        password_path,
        "PUT",
        {
            "currentPassword": old_password,
            "newPassword": new_password
        },
        token=employee,
        expected=204
    )

    # Both previously issued sessions must fail.

    request(
        "/users/me",
        token=employee,
        expected=401
    )

    request(
        "/users/me/profile",
        token=second_session,
        expected=401
    )

    login(
        employee_email,
        old_password,
        expected=401
    )

    employee = login(
        employee_email,
        new_password
    )

    # ==========================================
    # Persistence after password change
    # ==========================================

    saved_profile = request(
        "/users/me/profile",
        token=employee
    )

    for key, value in profile.items():
        assert saved_profile[key] == value, key

    assert request(
        avatar_path,
        token=employee
    )["image"] == second_avatar

    assert len(request(
        "/users/me/profile/skills",
        token=employee
    )) == 4

    # Remove avatar and verify fallback.

    request(
        avatar_path,
        "DELETE",
        token=employee,
        expected=(200, 204)
    )

    assert request(
        avatar_path,
        token=employee
    )["image"] is None

    # Other user's session must remain valid.

    request(
        "/users/me",
        token=other
    )

    print(
        "\nALL ACCOUNT MANAGEMENT TESTS PASSED",
        flush=True
    )


if __name__ == "__main__":
    main()