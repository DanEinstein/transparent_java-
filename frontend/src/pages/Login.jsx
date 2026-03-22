import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext.jsx";

export default function Login() {
  const [isRegistering, setIsRegistering] = useState(false);

  // Login fields
  const [userId, setUserId] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [confirmPassword, setConfirmPassword] = useState("");

  // Registration fields
  const [firstName, setFirstName] = useState("");
  const [lastName, setLastName] = useState("");
  const [preferredUsername, setPreferredUsername] = useState("");
  const [dateOfBirth, setDateOfBirth] = useState("");
  const [country, setCountry] = useState("Kenya");
  const [county, setCounty] = useState("");
  const [mobilePhone, setMobilePhone] = useState("");
  const [email, setEmail] = useState("");

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const navigate = useNavigate();
  const { login, register } = useAuth();

  const switchMode = () => {
    setIsRegistering(!isRegistering);
    setError("");
    setPassword("");
    setConfirmPassword("");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");

    if (isRegistering) {
      if (password !== confirmPassword) {
        setError("Passwords do not match!");
        setLoading(false);
        return;
      }

      const payload = {
        firstName,
        lastName,
        preferredUsername,
        dateOfBirth,
        country,
        county,
        mobilePhone,
        email,
        password,
        confirmPassword,
      };

      const result = await register(payload);
      if (result.success) {
        navigate("/dashboard");
      } else {
        setError(result.error);
      }
    } else {
      const result = await login({ userId, password });
      if (result.success) {
        navigate("/dashboard");
      } else {
        setError(result.error);
      }
    }

    setLoading(false);
  };

  const handleECitizenLogin = (e) => {
    e.preventDefault();
    alert("e-Citizen integration will be implemented by the backend team");
  };

  // ── Shared input class ──────────────────────────────────────────────────────
  const inputCls =
    "w-full px-4 py-2.5 bg-slate-50 dark:bg-background-dark border border-slate-200 dark:border-border-dark rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-all text-slate-900 dark:text-white placeholder:text-slate-400 dark:placeholder:text-slate-600 text-sm";
  const labelCls =
    "block text-xs font-semibold text-slate-700 dark:text-slate-300 mb-1";

  return (
    <div className="min-h-screen flex flex-col font-display bg-background-light dark:bg-background-dark text-slate-900 dark:text-slate-100">
      {/* ── Top Navigation Bar ─────────────────────────────────────────── */}
      <header className="w-full border-b border-slate-200 dark:border-border-dark bg-white/5 dark:bg-background-dark/50 backdrop-blur-md z-10">
        <div className="max-w-7xl mx-auto px-6 h-16 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <span className="material-symbols-outlined text-primary text-3xl font-bold">
              shield_with_heart
            </span>
            <h1 className="text-xl font-extrabold tracking-tight text-slate-900 dark:text-white">
              Transparent<span className="text-primary">Procure</span>
            </h1>
          </div>
          <nav className="hidden md:flex items-center gap-8">
            <a
              className="text-sm font-medium hover:text-primary transition-colors"
              href="#"
            >
              Home
            </a>
            <a
              className="text-sm font-medium hover:text-primary transition-colors"
              href="#"
            >
              About Oversight
            </a>
            <a
              className="text-sm font-medium hover:text-primary transition-colors"
              href="#"
            >
              Legal Framework
            </a>
            <button className="bg-primary/10 text-primary border border-primary/20 px-4 py-1.5 rounded-lg text-sm font-bold hover:bg-primary hover:text-background-dark transition-all">
              Support
            </button>
          </nav>
        </div>
      </header>

      {/* ── Main Content ───────────────────────────────────────────────── */}
      <main className="flex-1 flex items-center justify-center p-6 relative overflow-hidden geometric-bg">
        {/* Decorative glow blobs */}
        <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-primary/5 rounded-full blur-[120px] pointer-events-none" />
        <div className="absolute bottom-1/4 right-1/4 w-96 h-96 bg-blue-600/5 rounded-full blur-[120px] pointer-events-none" />

        <div
          className={`w-full z-20 transition-all duration-300 ${
            isRegistering ? "max-w-[700px]" : "max-w-[440px]"
          }`}
        >
          <div className="bg-white dark:bg-surface-dark rounded-xl shadow-2xl border border-slate-200 dark:border-border-dark overflow-hidden">
            {/* Card header */}
            <div className="p-8 pb-0 text-center">
              <div className="inline-flex items-center justify-center w-16 h-16 rounded-full bg-primary/10 mb-4">
                <span className="material-symbols-outlined text-primary text-4xl">
                  {isRegistering ? "how_to_reg" : "lock_open"}
                </span>
              </div>
              <h2 className="text-2xl font-bold text-slate-900 dark:text-white">
                {isRegistering
                  ? "Create Citizen Account"
                  : "Secure Oversight Portal"}
              </h2>
              <p className="text-slate-500 dark:text-slate-400 mt-2 text-sm">
                Integrity in Kenyan Public Procurement
              </p>
            </div>

            {/* Form */}
            <form className="p-8 space-y-5" onSubmit={handleSubmit}>
              {/* ── Error banner ── */}
              {error && (
                <div className="flex items-start gap-2 text-red-500 text-sm font-medium p-3 bg-red-500/10 rounded-lg border border-red-500/20">
                  <span className="material-symbols-outlined text-[18px] shrink-0 mt-0.5">
                    error
                  </span>
                  <span>{error}</span>
                </div>
              )}

              {/* ══════════════ REGISTRATION FIELDS ══════════════ */}
              {isRegistering ? (
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  {/* First Name */}
                  <div>
                    <label className={labelCls}>First Name</label>
                    <input
                      className={inputCls}
                      type="text"
                      placeholder="John"
                      value={firstName}
                      onChange={(e) => setFirstName(e.target.value)}
                      required
                    />
                  </div>

                  {/* Last Name */}
                  <div>
                    <label className={labelCls}>Last Name</label>
                    <input
                      className={inputCls}
                      type="text"
                      placeholder="Doe"
                      value={lastName}
                      onChange={(e) => setLastName(e.target.value)}
                      required
                    />
                  </div>

                  {/* Preferred Username */}
                  <div>
                    <label className={labelCls}>Preferred Username</label>
                    <input
                      className={inputCls}
                      type="text"
                      placeholder="john_doe_99"
                      value={preferredUsername}
                      onChange={(e) => setPreferredUsername(e.target.value)}
                      required
                    />
                  </div>

                  {/* Email */}
                  <div>
                    <label className={labelCls}>Email Address</label>
                    <input
                      className={inputCls}
                      type="email"
                      placeholder="user@gmail.com"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      required
                    />
                  </div>

                  {/* Date of Birth */}
                  <div>
                    <label className={labelCls}>Date of Birth</label>
                    <input
                      className={`${inputCls} dark:[color-scheme:dark]`}
                      type="date"
                      value={dateOfBirth}
                      onChange={(e) => setDateOfBirth(e.target.value)}
                      required
                    />
                  </div>

                  {/* Mobile Phone */}
                  <div>
                    <label className={labelCls}>Mobile Phone</label>
                    <input
                      className={inputCls}
                      type="tel"
                      placeholder="+254 700 000 000"
                      value={mobilePhone}
                      onChange={(e) => setMobilePhone(e.target.value)}
                      required
                    />
                  </div>

                  {/* Country */}
                  <div>
                    <label className={labelCls}>Country</label>
                    <input
                      className={inputCls}
                      type="text"
                      value={country}
                      onChange={(e) => setCountry(e.target.value)}
                      required
                    />
                  </div>

                  {/* County */}
                  <div>
                    <label className={labelCls}>County</label>
                    <input
                      className={inputCls}
                      type="text"
                      placeholder="e.g. Nairobi"
                      value={county}
                      onChange={(e) => setCounty(e.target.value)}
                      required
                    />
                  </div>

                  {/* Password */}
                  <div>
                    <label className={labelCls}>Password</label>
                    <div className="relative">
                      <input
                        className={`${inputCls} pr-10`}
                        type={showPassword ? "text" : "password"}
                        placeholder="••••••••"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                      />
                      <button
                        type="button"
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
                        onClick={() => setShowPassword(!showPassword)}
                        tabIndex={-1}
                      >
                        <span className="material-symbols-outlined text-xl">
                          {showPassword ? "visibility_off" : "visibility"}
                        </span>
                      </button>
                    </div>
                  </div>

                  {/* Confirm Password */}
                  <div>
                    <label className={labelCls}>Confirm Password</label>
                    <div className="relative">
                      <input
                        className={`${inputCls} pr-10`}
                        type={showPassword ? "text" : "password"}
                        placeholder="••••••••"
                        value={confirmPassword}
                        onChange={(e) => setConfirmPassword(e.target.value)}
                        required
                      />
                      <button
                        type="button"
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
                        onClick={() => setShowPassword(!showPassword)}
                        tabIndex={-1}
                      >
                        <span className="material-symbols-outlined text-xl">
                          {showPassword ? "visibility_off" : "visibility"}
                        </span>
                      </button>
                    </div>
                  </div>
                </div>
              ) : (
                /* ══════════════ LOGIN FIELDS ══════════════ */
                <>
                  {/* User ID */}
                  <div className="space-y-2">
                    <label
                      className="block text-sm font-semibold text-slate-700 dark:text-slate-300"
                      htmlFor="user-id"
                    >
                      Official Profile / Email
                    </label>
                    <div className="relative">
                      <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-xl">
                        person
                      </span>
                      <input
                        id="user-id"
                        className="w-full pl-11 pr-4 py-3 bg-slate-50 dark:bg-background-dark border border-slate-200 dark:border-border-dark rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-all text-slate-900 dark:text-white placeholder:text-slate-400 dark:placeholder:text-slate-600 text-sm"
                        type="text"
                        placeholder="Enter username or email"
                        value={userId}
                        onChange={(e) => setUserId(e.target.value)}
                        required
                      />
                    </div>
                  </div>

                  {/* Password */}
                  <div className="space-y-2">
                    <div className="flex justify-between items-center">
                      <label
                        className="block text-sm font-semibold text-slate-700 dark:text-slate-300"
                        htmlFor="password"
                      >
                        Secure Password
                      </label>
                      <a
                        className="text-xs font-medium text-primary hover:underline"
                        href="#"
                      >
                        Forgot Password?
                      </a>
                    </div>
                    <div className="relative">
                      <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-xl">
                        lock
                      </span>
                      <input
                        id="password"
                        className="w-full pl-11 pr-11 py-3 bg-slate-50 dark:bg-background-dark border border-slate-200 dark:border-border-dark rounded-lg focus:ring-2 focus:ring-primary focus:border-primary transition-all text-slate-900 dark:text-white placeholder:text-slate-400 dark:placeholder:text-slate-600 text-sm"
                        type={showPassword ? "text" : "password"}
                        placeholder="••••••••"
                        value={password}
                        onChange={(e) => setPassword(e.target.value)}
                        required
                      />
                      <button
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600 dark:hover:text-slate-200"
                        type="button"
                        onClick={() => setShowPassword(!showPassword)}
                      >
                        <span className="material-symbols-outlined text-xl">
                          {showPassword ? "visibility_off" : "visibility"}
                        </span>
                      </button>
                    </div>
                  </div>
                </>
              )}

              {/* ── Submit button ── */}
              <button
                type="submit"
                disabled={loading}
                className="w-full bg-primary hover:bg-yellow-400 text-background-dark font-black py-3.5 rounded-lg shadow-lg shadow-primary/20 transform active:scale-[0.98] transition-all disabled:opacity-50 disabled:cursor-not-allowed flex items-center justify-center gap-2"
              >
                {loading ? (
                  <>
                    <svg
                      className="animate-spin h-5 w-5 text-background-dark"
                      xmlns="http://www.w3.org/2000/svg"
                      fill="none"
                      viewBox="0 0 24 24"
                    >
                      <circle
                        className="opacity-25"
                        cx="12"
                        cy="12"
                        r="10"
                        stroke="currentColor"
                        strokeWidth="4"
                      />
                      <path
                        className="opacity-75"
                        fill="currentColor"
                        d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
                      />
                    </svg>
                    {isRegistering ? "Creating Account..." : "Logging in..."}
                  </>
                ) : (
                  <>
                    <span className="material-symbols-outlined text-[20px]">
                      {isRegistering ? "how_to_reg" : "login"}
                    </span>
                    {isRegistering
                      ? "Complete Registration"
                      : "Login to Dashboard"}
                  </>
                )}
              </button>

              {/* ── e-Citizen (login view only) ── */}
              {!isRegistering && (
                <>
                  <div className="relative py-1">
                    <div className="absolute inset-0 flex items-center">
                      <div className="w-full border-t border-slate-200 dark:border-border-dark" />
                    </div>
                    <div className="relative flex justify-center text-xs uppercase">
                      <span className="bg-white dark:bg-surface-dark px-2 text-slate-500 dark:text-slate-400">
                        Or integrate with
                      </span>
                    </div>
                  </div>

                  <button
                    type="button"
                    onClick={handleECitizenLogin}
                    className="w-full flex items-center justify-center gap-3 bg-slate-100 dark:bg-slate-800 hover:bg-slate-200 dark:hover:bg-slate-700 text-slate-900 dark:text-white font-semibold py-3 rounded-lg border border-slate-200 dark:border-slate-700 transition-all text-sm"
                  >
                    <div className="w-6 h-6 rounded-full overflow-hidden flex items-center justify-center bg-white shadow-sm border border-slate-100">
                      <img
                        alt="e-Citizen Logo"
                        className="w-4 h-4"
                        src="https://lh3.googleusercontent.com/aida-public/AB6AXuDPC07qLFaJP_r5KVQdF_tsKls2hGeEgOIq4c-4ND_yCF4kKpBBRyspTD9F4DzkNMkuV3AuMXKvVeqUBOAK1_1DP3D6woCI12BNJ_LDx3uGJGbZTPD_UCiMrK56IwQnE2zhr9IeVi-eMJwQ1c-gXvP3-oi-ZSQ13nuPhnjtwitqJG2gvtBDU3PfASOPppSnVCtHIg73mcoNFBbc-4pgIxD51C_CaQZzMXDPFNEoKXwKK_8JjGUFPjsLsiWszH3KdG3mOqTHOERfeIY"
                      />
                    </div>
                    Login with e-Citizen
                  </button>
                </>
              )}

              {/* ── Toggle login / register ── */}
              <div className="text-center pt-1">
                <button
                  type="button"
                  onClick={switchMode}
                  className="text-sm font-semibold text-slate-400 hover:text-primary transition-colors border-b border-transparent hover:border-primary pb-0.5"
                >
                  {isRegistering
                    ? "Already have an account? Log In"
                    : "Don't have an account? Register Now"}
                </button>
              </div>
            </form>

            {/* Legal notice inside card */}
            <div className="px-8 pb-8 text-center -mt-2">
              <p className="text-[10px] text-slate-400 dark:text-slate-500 uppercase tracking-widest leading-relaxed">
                Authorized access only. All activities are monitored by the
                <br />
                Public Procurement Regulatory Authority.
              </p>
            </div>
          </div>

          {/* Trust badges below card */}
          <div className="mt-6 flex justify-center gap-8 text-slate-500 dark:text-slate-400 text-xs">
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-sm">
                verified_user
              </span>
              <span>SSL Encrypted</span>
            </div>
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-sm">gavel</span>
              <span>Compliant with PPADA 2015</span>
            </div>
            <div className="flex items-center gap-1.5">
              <span className="material-symbols-outlined text-sm">lock</span>
              <span>Data Protected</span>
            </div>
          </div>
        </div>
      </main>

      {/* ── Page Footer ───────────────────────────────────────────────── */}
      <footer className="w-full py-6 border-t border-slate-200 dark:border-border-dark bg-white dark:bg-background-dark">
        <div className="max-w-7xl mx-auto px-6 flex flex-col md:flex-row justify-between items-center gap-4 text-sm text-slate-500">
          <p>© 2024 TransparentProcure Kenya. All rights reserved.</p>
          <div className="flex gap-6">
            <a className="hover:text-primary transition-colors" href="#">
              Privacy Policy
            </a>
            <a className="hover:text-primary transition-colors" href="#">
              Terms of Service
            </a>
            <a className="hover:text-primary transition-colors" href="#">
              Help Center
            </a>
          </div>
        </div>
      </footer>
    </div>
  );
}
