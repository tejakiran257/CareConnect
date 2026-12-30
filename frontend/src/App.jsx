import { useEffect, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes, Link, useNavigate } from 'react-router-dom';
import { ArrowRight, CalendarDays, HeartPulse, LogOut, MapPin, ShieldCheck, UserRound, Users } from 'lucide-react';
import { api } from './api';
import { AuthProvider, useAuth } from './AuthContext';
import './App.css';

function Shell({ children }) {
  const { session, logout } = useAuth();
  const navigate = useNavigate();
  const signOut = () => {
    logout();
    navigate('/');
  };
  return (
    <div className="app-shell">
      <header className="topbar">
        <Link className="brand" to="/">
          <HeartPulse size={25} strokeWidth={2.4} />
          <span>CareConnect</span>
        </Link>
        <nav>
          {session ? (
            <>
              <Link to="/dashboard">Dashboard</Link>
              <button className="icon-button" type="button" onClick={signOut} aria-label="Sign out">
                <LogOut size={18} /><span>Sign out</span>
              </button>
            </>
          ) : (
            <>
              <Link to="/login">Sign in</Link>
              <Link className="nav-action" to="/register">Create account</Link>
            </>
          )}
        </nav>
      </header>
      {children}
    </div>
  );
}

function Landing() {
  return (
    <Shell>
      <main>
        <section className="hero">
          <div className="hero-copy">
            <p className="hero-kicker">Trusted accompaniment for every hospital visit</p>
            <h1>Care that arrives with you.</h1>
            <p className="hero-lead">
              Book a verified companion for appointments, procedures, and the journey home.
            </p>
            <div className="hero-actions">
              <Link className="primary-button" to="/register">Book a companion <ArrowRight size={18} /></Link>
              <Link className="text-link" to="/companions">View companions</Link>
            </div>
          </div>
          <div className="care-visual" aria-label="Care companion and elder walking together">
            <div className="care-sun" />
            <div className="care-person care-person-one"><span /></div>
            <div className="care-person care-person-two"><span /></div>
            <div className="care-ground">
              <div className="ground-marker marker-one">Appointment</div>
              <div className="ground-marker marker-two">Safe return</div>
            </div>
          </div>
        </section>

        <section className="trust-strip" aria-label="CareConnect promises">
          <div><ShieldCheck /><span><strong>Verified profiles</strong><small>Identity and vehicle checked</small></span></div>
          <div><CalendarDays /><span><strong>One clear plan</strong><small>Schedule, fare, and status together</small></span></div>
          <div><MapPin /><span><strong>Door to door</strong><small>Pickup and hospital arrival</small></span></div>
        </section>
      </main>
    </Shell>
  );
}

function AuthPage({ mode }) {
  const { login, register } = useAuth();
  const navigate = useNavigate();
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phone: '', role: 'FAMILY' });

  const submit = async (event) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    try {
      if (mode === 'register') await register(form);
      else await login(form.email, form.password);
      navigate('/dashboard');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <Shell>
      <main className="auth-layout">
        <section className="auth-panel">
          <p className="section-label">{mode === 'register' ? 'Join CareConnect' : 'Welcome back'}</p>
          <h1>{mode === 'register' ? 'Create your care account.' : 'Sign in to continue.'}</h1>
          <form onSubmit={submit}>
            {mode === 'register' && (
              <label>Full name<input required value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} /></label>
            )}
            <label>Email address<input type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></label>
            {mode === 'register' && (
              <>
                <label>Phone number<input required value={form.phone} onChange={e => setForm({ ...form, phone: e.target.value })} /></label>
                <label>I am joining as
                  <select value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}>
                    <option value="FAMILY">A family member</option>
                    <option value="COMPANION">A care companion</option>
                  </select>
                </label>
              </>
            )}
            <label>Password<input type="password" required minLength={8} value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></label>
            {error && <p className="form-error">{error}</p>}
            <button className="primary-button full-button" disabled={loading}>
              {loading ? 'Please wait...' : mode === 'register' ? 'Create account' : 'Sign in'}
            </button>
          </form>
        </section>
        <aside className="auth-aside">
          <div className="aside-quote">“Every journey should feel planned, personal, and safe.”</div>
        </aside>
      </main>
    </Shell>
  );
}

function Companions() {
  const [companions, setCompanions] = useState([]);
  const [error, setError] = useState('');
  useEffect(() => {
    api('/api/companions').then(setCompanions).catch(err => setError(err.message));
  }, []);
  return (
    <Shell>
      <main className="content-page">
        <div className="page-heading"><p className="section-label">Available now</p><h1>Find a companion.</h1></div>
        {error && <p className="form-error">{error}</p>}
        <div className="companion-list">
          {companions.map(companion => (
            <article className="companion-row" key={companion.id}>
              <div className="avatar"><UserRound /></div>
              <div><h2>{companion.fullName}</h2><p>{companion.city} · {companion.languages}</p></div>
              <div className="companion-rate"><strong>₹{companion.hourlyRate}</strong><span>per hour</span></div>
              <div className="rating">{companion.averageRating || 'New'} <small>{companion.totalReviews} reviews</small></div>
              <Link className="text-link" to="/register">Choose</Link>
            </article>
          ))}
          {!companions.length && !error && <p className="empty-state">No verified companions are available yet.</p>}
        </div>
      </main>
    </Shell>
  );
}

function Protected({ children }) {
  const { session } = useAuth();
  return session ? children : <Navigate to="/login" replace />;
}

function Dashboard() {
  const { session } = useAuth();
  return (
    <Shell>
      {session.role === 'FAMILY' ? <FamilyDashboard /> : session.role === 'COMPANION' ? <CompanionDashboard /> : <AdminDashboard />}
    </Shell>
  );
}

function FamilyDashboard() {
  const [elders, setElders] = useState([]);
  const [trips, setTrips] = useState([]);
  const [companions, setCompanions] = useState([]);
  const [error, setError] = useState('');
  const [elderForm, setElderForm] = useState({ fullName: '', age: '', mobilityNotes: '', medicalConditions: '', emergencyContact: '', homeAddress: '' });
  const [tripForm, setTripForm] = useState({ elderId: '', companionId: '', pickupAddress: '', hospitalName: '', hospitalAddress: '', scheduledStart: '', scheduledEnd: '', specialInstructions: '' });

  const refresh = async () => {
    try {
      const [elderData, tripData, companionData] = await Promise.all([
        api('/api/elders'), api('/api/trips'), api('/api/companions'),
      ]);
      setElders(elderData || []); setTrips(tripData || []); setCompanions(companionData || []);
    } catch (err) { setError(err.message); }
  };
  useEffect(() => { refresh(); }, []);

  const addElder = async (event) => {
    event.preventDefault();
    try {
      await api('/api/elders', { method: 'POST', body: JSON.stringify({ ...elderForm, age: Number(elderForm.age) }) });
      setElderForm({ fullName: '', age: '', mobilityNotes: '', medicalConditions: '', emergencyContact: '', homeAddress: '' });
      await refresh();
    } catch (err) { setError(err.message); }
  };

  const bookTrip = async (event) => {
    event.preventDefault();
    try {
      await api('/api/trips', { method: 'POST', body: JSON.stringify({
        ...tripForm, elderId: Number(tripForm.elderId), companionId: Number(tripForm.companionId),
      }) });
      await refresh();
    } catch (err) { setError(err.message); }
  };

  return (
    <main className="dashboard">
      <div className="dashboard-heading"><div><p className="section-label">Family workspace</p><h1>Care today</h1></div></div>
      {error && <p className="form-error">{error}</p>}
      <section className="dashboard-grid">
        <div className="panel">
          <h2>People you care for</h2>
          {elders.map(elder => <div className="list-item" key={elder.id}><UserRound /><div><strong>{elder.fullName}</strong><span>{elder.age} years · {elder.emergencyContact}</span></div></div>)}
          {!elders.length && <p className="empty-state">Add an elder profile to begin.</p>}
          <form className="compact-form" onSubmit={addElder}>
            <input required placeholder="Full name" value={elderForm.fullName} onChange={e => setElderForm({ ...elderForm, fullName: e.target.value })} />
            <input required type="number" min="1" max="120" placeholder="Age" value={elderForm.age} onChange={e => setElderForm({ ...elderForm, age: e.target.value })} />
            <input required placeholder="Emergency contact" value={elderForm.emergencyContact} onChange={e => setElderForm({ ...elderForm, emergencyContact: e.target.value })} />
            <input required placeholder="Home address" value={elderForm.homeAddress} onChange={e => setElderForm({ ...elderForm, homeAddress: e.target.value })} />
            <textarea placeholder="Mobility or medical notes" value={elderForm.mobilityNotes} onChange={e => setElderForm({ ...elderForm, mobilityNotes: e.target.value })} />
            <button className="primary-button" type="submit">Add elder</button>
          </form>
        </div>
        <div className="panel">
          <h2>Upcoming care</h2>
          {trips.map(trip => (
            <div className="trip-item" key={trip.id}>
              <div className="trip-status">{trip.status}</div>
              <strong>{trip.hospitalName}</strong>
              <span>{trip.companionName} · ₹{trip.totalFare}</span>
              <small>{new Date(trip.scheduledStart).toLocaleString()}</small>
              {trip.pickupOtp && <code>Pickup OTP: {trip.pickupOtp}</code>}
            </div>
          ))}
          {!trips.length && <p className="empty-state">No trips booked yet.</p>}
          <form className="compact-form" onSubmit={bookTrip}>
            <select required value={tripForm.elderId} onChange={e => setTripForm({ ...tripForm, elderId: e.target.value })}>
              <option value="">Choose elder</option>{elders.map(elder => <option key={elder.id} value={elder.id}>{elder.fullName}</option>)}
            </select>
            <select required value={tripForm.companionId} onChange={e => setTripForm({ ...tripForm, companionId: e.target.value })}>
              <option value="">Choose companion</option>{companions.map(companion => <option key={companion.id} value={companion.id}>{companion.fullName}</option>)}
            </select>
            <input required placeholder="Pickup address" value={tripForm.pickupAddress} onChange={e => setTripForm({ ...tripForm, pickupAddress: e.target.value })} />
            <input required placeholder="Hospital name" value={tripForm.hospitalName} onChange={e => setTripForm({ ...tripForm, hospitalName: e.target.value })} />
            <input required placeholder="Hospital address" value={tripForm.hospitalAddress} onChange={e => setTripForm({ ...tripForm, hospitalAddress: e.target.value })} />
            <label>Start<input required type="datetime-local" value={tripForm.scheduledStart} onChange={e => setTripForm({ ...tripForm, scheduledStart: e.target.value })} /></label>
            <label>End<input required type="datetime-local" value={tripForm.scheduledEnd} onChange={e => setTripForm({ ...tripForm, scheduledEnd: e.target.value })} /></label>
            <button className="primary-button" type="submit">Book trip</button>
          </form>
        </div>
      </section>
    </main>
  );
}

function CompanionDashboard() {
  const [trips, setTrips] = useState([]);
  const [error, setError] = useState('');
  const [pickupOtp, setPickupOtp] = useState('');
  const [profile, setProfile] = useState({ vehicleModel: '', vehicleNumber: '', languages: '', city: '', hourlyRate: '', bio: '' });
  const refresh = () => api('/api/trips').then(setTrips).catch(err => setError(err.message));
  useEffect(() => { refresh(); }, []);
  const createProfile = async (event) => {
    event.preventDefault();
    try {
      await api('/api/companions', { method: 'POST', body: JSON.stringify({ ...profile, hourlyRate: Number(profile.hourlyRate) }) });
      setError('Profile created. An administrator will verify it.');
    } catch (err) { setError(err.message); }
  };
  const action = async (tripId, path) => {
    try { await api(`/api/trips/${tripId}/${path}`, { method: 'PATCH' }); await refresh(); } catch (err) { setError(err.message); }
  };
  const verifyPickup = async (tripId) => {
    try {
      await api(`/api/trips/${tripId}/pickup`, {
        method: 'PATCH',
        body: JSON.stringify({ otp: pickupOtp }),
      });
      setPickupOtp('');
      await refresh();
    } catch (err) { setError(err.message); }
  };
  return (
    <main className="dashboard">
      <div className="dashboard-heading"><div><p className="section-label">Companion workspace</p><h1>Your journeys</h1></div></div>
      {error && <p className="form-error">{error}</p>}
      <section className="dashboard-grid">
        <div className="panel">
          <h2>Companion profile</h2>
          <form className="compact-form" onSubmit={createProfile}>
            <input required placeholder="Vehicle model" value={profile.vehicleModel} onChange={e => setProfile({ ...profile, vehicleModel: e.target.value })} />
            <input required placeholder="Vehicle number" value={profile.vehicleNumber} onChange={e => setProfile({ ...profile, vehicleNumber: e.target.value })} />
            <input required placeholder="Languages" value={profile.languages} onChange={e => setProfile({ ...profile, languages: e.target.value })} />
            <input required placeholder="City" value={profile.city} onChange={e => setProfile({ ...profile, city: e.target.value })} />
            <input required type="number" min="0.01" step="0.01" placeholder="Hourly rate" value={profile.hourlyRate} onChange={e => setProfile({ ...profile, hourlyRate: e.target.value })} />
            <textarea placeholder="About you" value={profile.bio} onChange={e => setProfile({ ...profile, bio: e.target.value })} />
            <button className="primary-button" type="submit">Save profile</button>
          </form>
        </div>
        <div className="panel">
          <h2>Assigned trips</h2>
          {trips.map(trip => (
            <div className="trip-item" key={trip.id}>
              <div className="trip-status">{trip.status}</div><strong>{trip.hospitalName}</strong>
              <span>{trip.elderName} · {trip.pickupAddress}</span>
              {trip.status === 'BOOKED' && <button className="secondary-button" onClick={() => action(trip.id, 'confirm')}>Confirm trip</button>}
              {trip.status === 'CONFIRMED' && (
                <div className="pickup-actions">
                  <input aria-label="Pickup OTP" placeholder="6-digit pickup OTP" value={pickupOtp} onChange={e => setPickupOtp(e.target.value)} />
                  <button className="secondary-button" onClick={() => verifyPickup(trip.id)}>Verify pickup</button>
                </div>
              )}
              {trip.status === 'PICKED_UP' && <button className="secondary-button" onClick={() => action(trip.id, 'hospital')}>Mark at hospital</button>}
              {trip.status === 'AT_HOSPITAL' && <button className="secondary-button" onClick={() => action(trip.id, 'complete')}>Complete trip</button>}
            </div>
          ))}
          {!trips.length && <p className="empty-state">No assigned trips.</p>}
        </div>
      </section>
    </main>
  );
}

function AdminDashboard() {
  return (
    <main className="dashboard">
      <div className="dashboard-heading"><div><p className="section-label">Administrator</p><h1>Operations</h1></div></div>
      <section className="panel"><h2>Admin access</h2><p>Use the API to verify companion profiles and review all trips.</p></section>
    </main>
  );
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/" element={<Landing />} />
          <Route path="/login" element={<AuthPage mode="login" />} />
          <Route path="/register" element={<AuthPage mode="register" />} />
          <Route path="/companions" element={<Companions />} />
          <Route path="/dashboard" element={<Protected><Dashboard /></Protected>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
