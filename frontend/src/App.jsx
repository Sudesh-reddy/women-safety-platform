import { useEffect, useState } from "react";
import LiveSafetyMap from "./LiveSafetyMap";
import {
  createAlert,
  createIncidentReport,
  fetchAdminOverview,
  fetchDashboard,
  fetchMapFeed,
  login,
  register,
  updateAlertStatus,
  updateLocation,
  updateReportStatus
} from "./api";

const SESSION_KEY = "safesphere-session";

const defaultLoginForm = {
  email: "",
  password: ""
};

const defaultRegisterForm = {
  fullName: "",
  email: "",
  password: "",
  guardianPhone: "",
  homeZone: ""
};

const defaultAlertForm = {
  location: "",
  emergencyType: "Immediate danger",
  escalationLevel: "High",
  notes: ""
};

const defaultReportForm = {
  title: "",
  area: "",
  category: "Harassment",
  severity: "Medium",
  description: ""
};

const defaultLocationForm = {
  latitude: "",
  longitude: "",
  label: ""
};

function readStoredSession() {
  try {
    const raw = window.localStorage.getItem(SESSION_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch (error) {
    return null;
  }
}

function formatDate(value) {
  if (!value) {
    return "Just now";
  }

  return new Intl.DateTimeFormat("en-IN", {
    dateStyle: "medium",
    timeStyle: "short"
  }).format(new Date(value));
}

function App() {
  const [session, setSession] = useState(readStoredSession);
  const [authMode, setAuthMode] = useState("login");
  const [loginForm, setLoginForm] = useState(defaultLoginForm);
  const [registerForm, setRegisterForm] = useState(defaultRegisterForm);
  const [alertForm, setAlertForm] = useState(defaultAlertForm);
  const [reportForm, setReportForm] = useState(defaultReportForm);
  const [locationForm, setLocationForm] = useState(defaultLocationForm);
  const [dashboard, setDashboard] = useState(null);
  const [mapFeed, setMapFeed] = useState(null);
  const [adminOverview, setAdminOverview] = useState(null);
  const [activeView, setActiveView] = useState("dashboard");
  const [loading, setLoading] = useState(Boolean(readStoredSession()));
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [statusMessage, setStatusMessage] = useState("");

  useEffect(() => {
    if (!session?.token) {
      return;
    }

    loadWorkspace(session);
  }, [session?.token]);

  useEffect(() => {
    if (!dashboard?.currentUser) {
      return;
    }

    setAlertForm((current) => ({
      ...current,
      location: current.location || dashboard.currentUser.homeZone || ""
    }));

    setLocationForm({
      latitude: dashboard.currentUser.latitude ?? "",
      longitude: dashboard.currentUser.longitude ?? "",
      label: dashboard.currentUser.homeZone ?? ""
    });
  }, [dashboard?.currentUser]);

  async function loadWorkspace(activeSession = session) {
    if (!activeSession?.token) {
      return;
    }

    try {
      setLoading(true);
      setError("");

      const requests = [fetchDashboard(activeSession.token), fetchMapFeed(activeSession.token)];

      if (activeSession.user?.role === "ADMIN") {
        requests.push(fetchAdminOverview(activeSession.token));
      }

      const [dashboardData, mapData, adminData] = await Promise.all(requests);
      setDashboard(dashboardData);
      setMapFeed(mapData);
      setAdminOverview(adminData ?? null);
    } catch (loadError) {
      setError(loadError.message);

      if (loadError.message.toLowerCase().includes("session")) {
        clearSession();
      }
    } finally {
      setLoading(false);
    }
  }

  function persistSession(nextSession) {
    setSession(nextSession);
    window.localStorage.setItem(SESSION_KEY, JSON.stringify(nextSession));
  }

  function clearSession() {
    setSession(null);
    setDashboard(null);
    setMapFeed(null);
    setAdminOverview(null);
    setActiveView("dashboard");
    window.localStorage.removeItem(SESSION_KEY);
  }

  async function handleAuthSubmit(event) {
    event.preventDefault();

    try {
      setBusy(true);
      setError("");
      setStatusMessage("");

      const response =
        authMode === "login" ? await login(loginForm) : await register(registerForm);

      persistSession(response);
      setLoginForm(defaultLoginForm);
      setRegisterForm(defaultRegisterForm);
      setStatusMessage(`Welcome, ${response.user.fullName}.`);
    } catch (authError) {
      setError(authError.message);
    } finally {
      setBusy(false);
    }
  }

  async function handleAlertSubmit(event) {
    event.preventDefault();

    try {
      setBusy(true);
      const createdAlert = await createAlert(
        {
          ...alertForm,
          latitude: locationForm.latitude ? Number(locationForm.latitude) : null,
          longitude: locationForm.longitude ? Number(locationForm.longitude) : null
        },
        session.token
      );

      setStatusMessage(`Safety alert created with tracking id ${createdAlert.id}.`);
      setAlertForm({
        ...defaultAlertForm,
        location: dashboard?.currentUser?.homeZone || ""
      });
      await loadWorkspace();
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setBusy(false);
    }
  }

  async function handleReportSubmit(event) {
    event.preventDefault();

    try {
      setBusy(true);
      const createdReport = await createIncidentReport(
        {
          ...reportForm,
          latitude: locationForm.latitude ? Number(locationForm.latitude) : null,
          longitude: locationForm.longitude ? Number(locationForm.longitude) : null
        },
        session.token
      );

      setStatusMessage(`Incident report submitted for ${createdReport.area}.`);
      setReportForm(defaultReportForm);
      await loadWorkspace();
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setBusy(false);
    }
  }

  async function handleLocationSubmit(event) {
    event.preventDefault();

    try {
      setBusy(true);
      const updatedUser = await updateLocation(
        {
          latitude: Number(locationForm.latitude),
          longitude: Number(locationForm.longitude),
          label: locationForm.label
        },
        session.token
      );

      const nextSession = { ...session, user: updatedUser };
      persistSession(nextSession);
      setStatusMessage("Live location updated for your support network.");
      await loadWorkspace(nextSession);
    } catch (locationError) {
      setError(locationError.message);
    } finally {
      setBusy(false);
    }
  }

  function handleUseMyLocation() {
    if (!navigator.geolocation) {
      setError("Geolocation is not supported in this browser.");
      return;
    }

    setStatusMessage("Fetching your current location...");
    navigator.geolocation.getCurrentPosition(
      async (position) => {
        const nextForm = {
          latitude: position.coords.latitude.toFixed(5),
          longitude: position.coords.longitude.toFixed(5),
          label: locationForm.label || dashboard?.currentUser?.homeZone || "Live location"
        };

        setLocationForm(nextForm);

        try {
          setBusy(true);
          const updatedUser = await updateLocation(
            {
              latitude: Number(nextForm.latitude),
              longitude: Number(nextForm.longitude),
              label: nextForm.label
            },
            session.token
          );
          const nextSession = { ...session, user: updatedUser };
          persistSession(nextSession);
          setStatusMessage("Current device location shared successfully.");
          await loadWorkspace(nextSession);
        } catch (locationError) {
          setError(locationError.message);
        } finally {
          setBusy(false);
        }
      },
      () => {
        setError("Unable to access your device location.");
      }
    );
  }

  async function handleAdminStatusUpdate(type, id, nextStatus) {
    try {
      setBusy(true);

      if (type === "alert") {
        await updateAlertStatus(id, nextStatus, session.token);
      } else {
        await updateReportStatus(id, nextStatus, session.token);
      }

      setStatusMessage("Admin review updated.");
      await loadWorkspace();
    } catch (updateError) {
      setError(updateError.message);
    } finally {
      setBusy(false);
    }
  }

  if (!session?.token) {
    return (
      <div className="auth-page">
        <section className="auth-hero">
          <p className="eyebrow">SafeSphere Platform</p>
          <h1>Women safety, live support, reporting, and action in one system.</h1>
          <p className="hero-text">
            This build now includes login, database-backed records, location sharing, map
            visibility, and an admin review dashboard for alerts and incident moderation.
          </p>
          <div className="hero-badges">
            <span>React Frontend</span>
            <span>Java Backend</span>
            <span>Persistent H2 Database</span>
          </div>
          <div className="demo-card">
            <strong>Demo accounts</strong>
            <p>User: meera@safesphere.com / user123</p>
            <p>Admin: admin@safesphere.com / admin123</p>
          </div>
        </section>

        <section className="auth-panel">
          <div className="auth-tabs">
            <button
              className={authMode === "login" ? "tab-active" : ""}
              onClick={() => setAuthMode("login")}
              type="button"
            >
              Login
            </button>
            <button
              className={authMode === "register" ? "tab-active" : ""}
              onClick={() => setAuthMode("register")}
              type="button"
            >
              Register
            </button>
          </div>

          <form className="form-grid" onSubmit={handleAuthSubmit}>
            {authMode === "login" ? (
              <>
                <input
                  value={loginForm.email}
                  onChange={(event) => setLoginForm({ ...loginForm, email: event.target.value })}
                  placeholder="Email address"
                  required
                />
                <input
                  type="password"
                  value={loginForm.password}
                  onChange={(event) =>
                    setLoginForm({ ...loginForm, password: event.target.value })
                  }
                  placeholder="Password"
                  required
                />
              </>
            ) : (
              <>
                <input
                  value={registerForm.fullName}
                  onChange={(event) =>
                    setRegisterForm({ ...registerForm, fullName: event.target.value })
                  }
                  placeholder="Full name"
                  required
                />
                <input
                  value={registerForm.email}
                  onChange={(event) =>
                    setRegisterForm({ ...registerForm, email: event.target.value })
                  }
                  placeholder="Email address"
                  required
                />
                <input
                  type="password"
                  value={registerForm.password}
                  onChange={(event) =>
                    setRegisterForm({ ...registerForm, password: event.target.value })
                  }
                  placeholder="Password"
                  required
                />
                <input
                  value={registerForm.guardianPhone}
                  onChange={(event) =>
                    setRegisterForm({ ...registerForm, guardianPhone: event.target.value })
                  }
                  placeholder="Guardian phone"
                  required
                />
                <input
                  value={registerForm.homeZone}
                  onChange={(event) =>
                    setRegisterForm({ ...registerForm, homeZone: event.target.value })
                  }
                  placeholder="Home zone or safe area"
                  required
                />
              </>
            )}

            <button className="primary-button" type="submit" disabled={busy}>
              {busy ? "Please wait..." : authMode === "login" ? "Access SafeSphere" : "Create account"}
            </button>
          </form>

          {error && <p className="status-text danger-text">{error}</p>}
        </section>
      </div>
    );
  }

  const currentUser = dashboard?.currentUser || session.user;
  const canViewAdmin = session.user?.role === "ADMIN";

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">SafeSphere Control Room</p>
          <h1>Stay connected, visible, and supported.</h1>
          <p className="hero-text">
            Logged in as {currentUser?.fullName} ({currentUser?.role}).
          </p>
        </div>
        <div className="topbar-actions">
          <button
            className={activeView === "dashboard" ? "nav-pill active-pill" : "nav-pill"}
            onClick={() => setActiveView("dashboard")}
            type="button"
          >
            Dashboard
          </button>
          <button
            className={activeView === "map" ? "nav-pill active-pill" : "nav-pill"}
            onClick={() => setActiveView("map")}
            type="button"
          >
            Safety Map
          </button>
          {canViewAdmin && (
            <button
              className={activeView === "admin" ? "nav-pill active-pill" : "nav-pill"}
              onClick={() => setActiveView("admin")}
              type="button"
            >
              Admin
            </button>
          )}
          <button className="ghost-button" onClick={clearSession} type="button">
            Logout
          </button>
        </div>
      </header>

      {(loading || busy) && <section className="panel">Syncing platform data...</section>}
      {error && <section className="panel danger-text">{error}</section>}
      {statusMessage && <section className="panel success-text">{statusMessage}</section>}

      {dashboard && (
        <>
          <section className="metrics-grid">
            <article className="metric-card">
              <p>Trusted Contacts</p>
              <strong>{dashboard.contacts.length}</strong>
              <span>Support people prioritized for alerts</span>
            </article>
            <article className="metric-card">
              <p>Support Resources</p>
              <strong>{dashboard.resources.length}</strong>
              <span>Verified legal, health, and helpline options</span>
            </article>
            <article className="metric-card">
              <p>Community Groups</p>
              <strong>{dashboard.groups.length}</strong>
              <span>Local networks and volunteers available nearby</span>
            </article>
            <article className="metric-card">
              <p>Shared Location</p>
              <strong>
                {currentUser?.latitude && currentUser?.longitude ? "Active" : "Not shared"}
              </strong>
              <span>{currentUser?.homeZone || "Add a safe zone label"}</span>
            </article>
          </section>

          {activeView === "dashboard" && (
            <main className="dashboard-grid">
              <section className="panel accent-panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Emergency Action</p>
                    <h2>Trigger an SOS alert</h2>
                  </div>
                </div>
                <form className="form-grid" onSubmit={handleAlertSubmit}>
                  <input
                    value={alertForm.location}
                    onChange={(event) =>
                      setAlertForm({ ...alertForm, location: event.target.value })
                    }
                    placeholder="Current location"
                    required
                  />
                  <select
                    value={alertForm.emergencyType}
                    onChange={(event) =>
                      setAlertForm({ ...alertForm, emergencyType: event.target.value })
                    }
                  >
                    <option>Immediate danger</option>
                    <option>Need escort</option>
                    <option>Medical support</option>
                    <option>Unsafe transport</option>
                  </select>
                  <select
                    value={alertForm.escalationLevel}
                    onChange={(event) =>
                      setAlertForm({ ...alertForm, escalationLevel: event.target.value })
                    }
                  >
                    <option>High</option>
                    <option>Critical</option>
                    <option>Moderate</option>
                  </select>
                  <textarea
                    rows="4"
                    value={alertForm.notes}
                    onChange={(event) => setAlertForm({ ...alertForm, notes: event.target.value })}
                    placeholder="Short note for responders"
                  />
                  <button className="primary-button" type="submit">
                    Send Safety Alert
                  </button>
                </form>
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Live Location</p>
                    <h2>Share your map position</h2>
                  </div>
                  <button className="secondary-button" onClick={handleUseMyLocation} type="button">
                    Use my current location
                  </button>
                </div>
                <form className="form-grid" onSubmit={handleLocationSubmit}>
                  <input
                    value={locationForm.latitude}
                    onChange={(event) =>
                      setLocationForm({ ...locationForm, latitude: event.target.value })
                    }
                    placeholder="Latitude"
                    required
                  />
                  <input
                    value={locationForm.longitude}
                    onChange={(event) =>
                      setLocationForm({ ...locationForm, longitude: event.target.value })
                    }
                    placeholder="Longitude"
                    required
                  />
                  <input
                    value={locationForm.label}
                    onChange={(event) =>
                      setLocationForm({ ...locationForm, label: event.target.value })
                    }
                    placeholder="Location label"
                    required
                  />
                  <button className="secondary-button" type="submit">
                    Update Shared Location
                  </button>
                </form>
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Trusted Circle</p>
                    <h2>Emergency contacts</h2>
                  </div>
                </div>
                <div className="list-stack">
                  {dashboard.contacts.map((contact) => (
                    <article className="list-card" key={contact.id}>
                      <div>
                        <strong>{contact.name}</strong>
                        <p>{contact.relationship}</p>
                      </div>
                      <div className="list-meta">
                        <span>{contact.phone}</span>
                        <span>Priority {contact.priorityOrder}</span>
                      </div>
                    </article>
                  ))}
                </div>
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Verified Help</p>
                    <h2>Resource centers</h2>
                  </div>
                </div>
                <div className="list-stack">
                  {dashboard.resources.map((resource) => (
                    <article className="resource-card" key={resource.id}>
                      <div>
                        <strong>{resource.name}</strong>
                        <p>{resource.type}</p>
                      </div>
                      <div className="list-meta">
                        <span>{resource.address}</span>
                        <span>{resource.availability}</span>
                      </div>
                    </article>
                  ))}
                </div>
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Unsafe Zone Reporting</p>
                    <h2>Submit an incident report</h2>
                  </div>
                </div>
                <form className="form-grid" onSubmit={handleReportSubmit}>
                  <input
                    value={reportForm.title}
                    onChange={(event) => setReportForm({ ...reportForm, title: event.target.value })}
                    placeholder="Report title"
                    required
                  />
                  <input
                    value={reportForm.area}
                    onChange={(event) => setReportForm({ ...reportForm, area: event.target.value })}
                    placeholder="Area or landmark"
                    required
                  />
                  <select
                    value={reportForm.category}
                    onChange={(event) =>
                      setReportForm({ ...reportForm, category: event.target.value })
                    }
                  >
                    <option>Harassment</option>
                    <option>Poor lighting</option>
                    <option>Unsafe transport</option>
                    <option>Stalking</option>
                  </select>
                  <select
                    value={reportForm.severity}
                    onChange={(event) =>
                      setReportForm({ ...reportForm, severity: event.target.value })
                    }
                  >
                    <option>Medium</option>
                    <option>High</option>
                    <option>Critical</option>
                  </select>
                  <textarea
                    rows="4"
                    value={reportForm.description}
                    onChange={(event) =>
                      setReportForm({ ...reportForm, description: event.target.value })
                    }
                    placeholder="Describe the safety issue"
                    required
                  />
                  <button className="secondary-button" type="submit">
                    Submit Report
                  </button>
                </form>
              </section>

              <section className="panel warm-panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Community Support</p>
                    <h2>Groups and activity</h2>
                  </div>
                </div>
                <div className="group-grid">
                  {dashboard.groups.map((group) => (
                    <article className="group-card" key={group.id}>
                      <strong>{group.name}</strong>
                      <p>{group.focus}</p>
                      <span>{group.region}</span>
                      <small>
                        {group.members} members - {group.meetingPoint}
                      </small>
                    </article>
                  ))}
                </div>
                <div className="timeline">
                  {dashboard.alerts.slice(0, 4).map((alert) => (
                    <article className="timeline-item" key={alert.id}>
                      <div>
                        <strong>{alert.emergencyType}</strong>
                        <p>{alert.location}</p>
                      </div>
                      <div className="timeline-meta">
                        <span>{alert.status}</span>
                        <span>{formatDate(alert.createdAt)}</span>
                      </div>
                    </article>
                  ))}
                </div>
              </section>
            </main>
          )}

          {activeView === "map" && (
            <main className="map-layout">
              <section className="panel map-panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Live Map</p>
                    <h2>Location awareness and nearby hotspots</h2>
                  </div>
                </div>
                <LiveSafetyMap mapFeed={mapFeed} />
              </section>

              <section className="panel">
                <div className="panel-heading">
                  <div>
                    <p className="section-label">Map Insights</p>
                    <h2>What the map is showing</h2>
                  </div>
                </div>
                <div className="map-insight-grid">
                  <article className="insight-card">
                    <strong>{mapFeed?.alertPins?.length || 0}</strong>
                    <p>Recent alert hotspots</p>
                  </article>
                  <article className="insight-card">
                    <strong>{mapFeed?.reportPins?.length || 0}</strong>
                    <p>Reported unsafe locations</p>
                  </article>
                  <article className="insight-card">
                    <strong>{mapFeed?.resourcePins?.length || 0}</strong>
                    <p>Nearby support resources</p>
                  </article>
                </div>

                <div className="list-stack">
                  {mapFeed?.alertPins?.map((pin) => (
                    <article className="list-card" key={`alert-pin-${pin.id}`}>
                      <div>
                        <strong>{pin.label}</strong>
                        <p>{pin.details}</p>
                      </div>
                      <div className="list-meta">
                        <span>{pin.latitude}</span>
                        <span>{pin.longitude}</span>
                      </div>
                    </article>
                  ))}
                </div>
              </section>
            </main>
          )}

          {activeView === "admin" && canViewAdmin && adminOverview && (
            <main className="admin-layout">
              <section className="metrics-grid">
                <article className="metric-card">
                  <p>Total Users</p>
                  <strong>{adminOverview.totalUsers}</strong>
                  <span>Registered community members</span>
                </article>
                <article className="metric-card">
                  <p>Active Alerts</p>
                  <strong>{adminOverview.activeAlerts}</strong>
                  <span>Alerts not yet marked resolved</span>
                </article>
                <article className="metric-card">
                  <p>Pending Reports</p>
                  <strong>{adminOverview.pendingReports}</strong>
                  <span>Reports waiting for admin action</span>
                </article>
                <article className="metric-card">
                  <p>Verified Resources</p>
                  <strong>{adminOverview.verifiedResources}</strong>
                  <span>Support entries validated by admins</span>
                </article>
              </section>

              <section className="dashboard-grid">
                <section className="panel">
                  <div className="panel-heading">
                    <div>
                      <p className="section-label">Recent Users</p>
                      <h2>New members</h2>
                    </div>
                  </div>
                  <div className="list-stack">
                    {adminOverview.recentUsers.map((user) => (
                      <article className="list-card" key={user.id}>
                        <div>
                          <strong>{user.fullName}</strong>
                          <p>{user.email}</p>
                        </div>
                        <div className="list-meta">
                          <span>{user.role}</span>
                          <span>{user.homeZone}</span>
                        </div>
                      </article>
                    ))}
                  </div>
                </section>

                <section className="panel">
                  <div className="panel-heading">
                    <div>
                      <p className="section-label">Alert Moderation</p>
                      <h2>Update alert statuses</h2>
                    </div>
                  </div>
                  <div className="moderation-list">
                    {adminOverview.latestAlerts.map((alert) => (
                      <article className="moderation-card" key={alert.id}>
                        <div>
                          <strong>{alert.requesterName}</strong>
                          <p>{alert.location}</p>
                          <small>{alert.emergencyType} - {formatDate(alert.createdAt)}</small>
                        </div>
                        <select
                          value={alert.status}
                          onChange={(event) =>
                            handleAdminStatusUpdate("alert", alert.id, event.target.value)
                          }
                        >
                          <option>Escalated to support circle</option>
                          <option>Responders notified</option>
                          <option>Volunteer assigned</option>
                          <option>Resolved</option>
                        </select>
                      </article>
                    ))}
                  </div>
                </section>

                <section className="panel">
                  <div className="panel-heading">
                    <div>
                      <p className="section-label">Report Moderation</p>
                      <h2>Review unsafe-zone reports</h2>
                    </div>
                  </div>
                  <div className="moderation-list">
                    {adminOverview.latestReports.map((report) => (
                      <article className="moderation-card" key={report.id}>
                        <div>
                          <strong>{report.title}</strong>
                          <p>{report.area}</p>
                          <small>{report.category} - {formatDate(report.createdAt)}</small>
                        </div>
                        <select
                          value={report.status}
                          onChange={(event) =>
                            handleAdminStatusUpdate("report", report.id, event.target.value)
                          }
                        >
                          <option>Submitted for moderation</option>
                          <option>Pending review</option>
                          <option>Escalated</option>
                          <option>Resolved</option>
                        </select>
                      </article>
                    ))}
                  </div>
                </section>
              </section>
            </main>
          )}
        </>
      )}
    </div>
  );
}

export default App;
