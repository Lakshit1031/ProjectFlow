let token = sessionStorage.getItem("projectflow_token") || "";

export const getToken = () => token;

export const setToken = (value) => {
  token = value || "";

  if (token) {
    sessionStorage.setItem("projectflow_token", token);
  } else {
    sessionStorage.removeItem("projectflow_token");
  }
};
export async function api(path, method = "GET", body) {
  const auth = path.startsWith("/auth/"),
    current = token;
  const response = await fetch("/api/v1" + path, {
    method,
    headers: {
      Accept: "application/json",
      ...(body ? { "Content-Type": "application/json" } : {}),
      ...(!auth && current ? { Authorization: "Bearer " + current } : {}),
    },
    body: JSON.stringify(body),
  }).catch(() => {
    throw Error("Cannot reach the API gateway. Check port 8080.");
  });
  if (response.status === 204) return null;
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    if (response.status === 401 && !auth && current === token)
      window.dispatchEvent(new Event("expired"));
    const msg = {
      401: auth ? "Invalid email or password." : "Please sign in again.",
      403: "Access denied. Check your role.",
      500: "Service error. Check the gateway and service logs.",
    };
    throw Object.assign(
      Error(
        Object.values(data?.errors || {}).join(" ") ||
          data?.message ||
          msg[response.status] ||
          "Request failed (" + response.status + ")",
      ),
      { status: response.status },
    );
  }
  if (!data) throw Error("Unexpected response. Check the /api connection.");
  return data;
}
