import { useEffect, useState } from "react";
import { useAuth } from "../context/AuthContext";
import {
  dashboardAPI,
  tendersAPI,
  registryAPI,
  feedAPI,
} from "../api/apiService";

export default function Dashboard() {
  const { user } = useAuth();

  const [tenders, setTenders] = useState([]);
  const [contractors, setContractors] = useState([]);
  const [posts, setPosts] = useState([]);
  const [dashboardStats, setDashboardStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [tendersRes, contractorsRes, postsRes, statsRes] =
          await Promise.all([
            tendersAPI.getTenders(),
            registryAPI.getContractors(),
            feedAPI.getPosts(),
            dashboardAPI.getStats(),
          ]);

        const tendersPayload = tendersRes.data;
        const tendersItems = Array.isArray(tendersPayload)
          ? tendersPayload
          : tendersPayload?.data?.items ||
            tendersPayload?.data ||
            tendersPayload?.items ||
            [];

        const contractorsPayload = contractorsRes.data;
        const contractorsItems = Array.isArray(contractorsPayload)
          ? contractorsPayload
          : contractorsPayload?.data?.items ||
            contractorsPayload?.data ||
            contractorsPayload?.items ||
            [];

        const postsPayload = postsRes.data;
        const postsItems = Array.isArray(postsPayload)
          ? postsPayload
          : postsPayload?.data?.items ||
            postsPayload?.data ||
            postsPayload?.items ||
            [];

        const statsPayload = statsRes.data;
        const statsObj = statsPayload?.data || statsPayload;

        setTenders(tendersItems);
        setContractors(contractorsItems);
        setPosts(postsItems);
        setDashboardStats(statsObj);
        setLoading(false);
      } catch (err) {
        console.error("Dashboard Sync Error:", err);
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  const flaggedAnomalies = tenders.filter(
    (t) =>
      t.is_critical || Number(t.value) / (Number(t.benchmark_value) || 1) > 1.5,
  );

  let avgVariance = 0;
  if (dashboardStats) {
    avgVariance = dashboardStats.avgBidDeviation || 0;
  } else if (flaggedAnomalies.length > 0) {
    const totalVar = flaggedAnomalies.reduce((sum, t) => {
      const val = Number(t.value) || 0;
      const bench = Number(t.benchmark_value) || 1;
      return sum + (val / bench - 1) * 100;
    }, 0);
    avgVariance = (totalVar / flaggedAnomalies.length).toFixed(1);
  }

  const highRiskContractors = [...contractors]
    .sort((a, b) => (a.trust_score || 0) - (b.trust_score || 0))
    .slice(0, 3);

  const recentPosts = [...posts].reverse().slice(0, 5);

  const displayName =
    user?.name ||
    (user?.firstName
      ? `${user.firstName} ${user.lastName || ""}`.trim()
      : null) ||
    user?.preferredUsername ||
    "Officer";
  const displayRole = user?.role ? user.role.replace(/_/g, " ") : "Citizen";

  if (loading) {
    return (
      <div className="flex-1 overflow-y-auto p-8 custom-scrollbar flex items-center justify-center bg-background-dark">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary mx-auto"></div>
          <p className="mt-4 text-slate-400 uppercase tracking-widest text-xs font-bold">
            Aggregating Infrastructure...
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className="flex flex-col lg:flex-row h-full overflow-hidden bg-background-dark">
      <div className="flex-1 overflow-y-auto p-8 custom-scrollbar">
        {/* ── Personalised Welcome Header ── */}
        <div className="flex items-start justify-between mb-8">
          <div>
            <p className="text-primary text-[10px] font-black uppercase tracking-[0.2em] mb-1">
              Welcome back
            </p>
            <h2 className="text-2xl font-black tracking-tight text-white mb-1">
              {displayName}
            </h2>
            <p className="text-slate-400 text-sm">
              <span className="text-primary font-semibold">{displayRole}</span>{" "}
              — Real-time procurement oversight and contractor reputation
              tracking across Kenya.
            </p>
          </div>
          <div className="hidden md:flex flex-col items-end gap-1">
            <span className="text-[10px] font-black text-slate-500 uppercase tracking-widest">
              Signed in as
            </span>
            <span className="text-xs font-bold text-slate-300">
              {user?.email || ""}
            </span>
            <span className="text-[9px] font-mono text-primary/70">
              {user?.preferredUsername ? `@${user.preferredUsername}` : ""}
            </span>
          </div>
        </div>

        {/* Dynamic Stats Grid */}
        <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
          <div className="bg-surface-dark p-6 rounded-xl border border-slate-800 shadow-xl">
            <div className="flex items-center justify-between mb-4">
              <span className="text-slate-400 text-[10px] font-black uppercase tracking-widest">
                Avg Bid Deviation
              </span>
              <span className="material-symbols-outlined text-primary text-[20px]">
                trending_up
              </span>
            </div>
            <div className="flex items-end gap-3">
              <span className="text-4xl font-black text-white">
                +{avgVariance}%
              </span>
            </div>
            <p className="text-[10px] text-slate-500 mt-2 uppercase tracking-widest font-bold">
              Among flagged tenders
            </p>
          </div>
          <div className="bg-surface-dark p-6 rounded-xl border border-slate-800 shadow-xl">
            <div className="flex items-center justify-between mb-4">
              <span className="text-slate-400 text-[10px] font-black uppercase tracking-widest">
                Active Tenders
              </span>
              <span className="material-symbols-outlined text-primary text-[20px]">
                assignment
              </span>
            </div>
            <div className="flex items-end gap-3">
              <span className="text-4xl font-black text-white">
                {dashboardStats?.activeTenders || tenders.length}
              </span>
            </div>
            <p className="text-[10px] text-slate-500 mt-2 uppercase tracking-widest font-bold">
              Across all monitored counties
            </p>
          </div>
          <div className="bg-surface-dark p-6 rounded-xl border border-slate-800 shadow-xl">
            <div className="flex items-center justify-between mb-4">
              <span className="text-slate-400 text-[10px] font-black uppercase tracking-widest">
                Flagged Anomalies
              </span>
              <span className="material-symbols-outlined text-primary text-[20px]">
                warning
              </span>
            </div>
            <div className="flex items-end gap-3">
              <span className="text-4xl font-black text-white">
                {dashboardStats?.flaggedAnomalies || flaggedAnomalies.length}
              </span>
            </div>
            <p className="text-[10px] text-slate-500 mt-2 uppercase tracking-widest font-bold">
              Requiring immediate review
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Contractor Reputation Card */}
          <div className="bg-surface-dark rounded-xl border border-slate-800 p-6">
            <h3 className="text-white font-black text-sm uppercase tracking-widest mb-6 flex items-center gap-2">
              <span className="material-symbols-outlined text-primary text-lg">
                verified_user
              </span>
              Highest Risk Contractors
            </h3>
            <div className="space-y-6">
              {highRiskContractors.map((contractor, index) => (
                <div key={index} className="flex items-center gap-4">
                  <div className="flex-1">
                    <div className="flex justify-between mb-1">
                      <span className="text-sm font-bold text-slate-300">
                        {contractor.name || contractor.title}
                      </span>
                      <span
                        className={`text-sm font-black ${contractor.trust_score >= 80 ? "text-primary" : contractor.trust_score >= 50 ? "text-amber-500" : "text-rose-500"}`}
                      >
                        {contractor.trust_score}/100
                      </span>
                    </div>
                    <div className="flex justify-between items-center mb-2">
                      <span className="text-[9px] text-slate-500 uppercase tracking-widest font-mono">
                        PIN:{" "}
                        {contractor.kra_pin || contractor.kraPin || "PENDING"}
                      </span>
                    </div>
                    <div className="h-1.5 w-full bg-slate-800 rounded-full overflow-hidden">
                      <div
                        className={`h-full rounded-full ${contractor.trust_score >= 80 ? "bg-primary" : contractor.trust_score >= 50 ? "bg-amber-500" : "bg-rose-500"}`}
                        style={{ width: `${contractor.trust_score}%` }}
                      ></div>
                    </div>
                  </div>
                </div>
              ))}
              {highRiskContractors.length === 0 && (
                <p className="text-slate-500 text-sm">
                  No contractor data available.
                </p>
              )}
            </div>
          </div>

          {/* Bid Rigging Alert Widget */}
          <div className="bg-slate-900 rounded-xl border border-rose-500/20 p-6 relative overflow-hidden">
            <div className="absolute top-0 right-0 p-4 opacity-5">
              <span className="material-symbols-outlined text-[100px] text-rose-500">
                security
              </span>
            </div>
            <div className="relative z-10">
              <div className="flex items-center gap-3 mb-6">
                <span className="flex h-2 w-2 rounded-full bg-rose-500 animate-pulse"></span>
                <h3 className="text-rose-500 font-black text-[10px] uppercase tracking-widest">
                  Bid-Rigging Alert
                </h3>
              </div>
              <div className="bg-rose-500/5 p-4 rounded-lg border border-rose-500/10 mb-4">
                <p className="text-2xl font-black text-white">
                  Cluster Detection
                </p>
                <p className="text-xs text-slate-400 mt-2 font-medium leading-relaxed">
                  Multiple bids from different KRA PINs originating from the
                  same IP block detected in Nairobi region.
                </p>
              </div>
              <div className="flex items-center gap-2 text-rose-400 text-xs font-bold">
                <span className="material-symbols-outlined text-[16px]">
                  flag
                </span>
                {flaggedAnomalies.length} tender(s) flagged for review
              </div>
            </div>
          </div>
        </div>

        {/* Price Anomalies Table */}
        <div className="mt-8 bg-surface-dark rounded-xl border border-slate-800 overflow-hidden shadow-xl">
          <div className="px-6 py-4 border-b border-slate-800 flex justify-between items-center bg-slate-900/50">
            <h3 className="text-white font-black text-xs uppercase tracking-widest">
              Recent Price Anomalies
            </h3>
            <span className="text-[10px] text-slate-500 font-bold uppercase tracking-widest">
              {flaggedAnomalies.length} flagged
            </span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left">
              <thead>
                <tr className="bg-slate-900 border-b border-slate-800 text-slate-500 text-[9px] uppercase font-black tracking-widest">
                  <th className="px-6 py-4">Project Name</th>
                  <th className="px-6 py-4">Category</th>
                  <th className="px-6 py-4">Quoted (KES)</th>
                  <th className="px-6 py-4">Market Avg</th>
                  <th className="px-6 py-4">Variance</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800 text-sm">
                {flaggedAnomalies.length === 0 ? (
                  <tr>
                    <td
                      colSpan="5"
                      className="px-6 py-8 text-center text-slate-500 text-xs font-bold"
                    >
                      No price anomalies detected.
                    </td>
                  </tr>
                ) : (
                  flaggedAnomalies.slice(0, 4).map((anomaly, index) => {
                    const val = Number(anomaly.value) || 0;
                    const bench = Number(anomaly.benchmark_value) || 1;
                    const varianceRaw = (val / bench - 1) * 100;
                    return (
                      <tr
                        key={index}
                        className="hover:bg-slate-800/30 transition-colors"
                      >
                        <td className="px-6 py-4 font-bold text-white text-xs">
                          {anomaly.title || anomaly.name}
                        </td>
                        <td className="px-6 py-4 text-slate-400 text-xs">
                          {anomaly.category}
                        </td>
                        <td className="px-6 py-4 font-mono font-bold text-xs">
                          {(val / 1000000).toFixed(1)}M
                        </td>
                        <td className="px-6 py-4 font-mono text-slate-500 text-xs">
                          {(bench / 1000000).toFixed(1)}M
                        </td>
                        <td className="px-6 py-4">
                          <span className="font-black text-xs text-rose-500">
                            +{varianceRaw.toFixed(0)}%
                          </span>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        </div>
      </div>

      {/* Right Side Panel — Live Ward Feed */}
      <aside className="w-80 flex flex-col bg-surface-dark border-l border-slate-800 shrink-0">
        <div className="p-6 border-b border-slate-800 bg-slate-900/50">
          <div className="flex items-center gap-2 mb-2">
            <span className="flex h-2 w-2 rounded-full bg-primary animate-pulse"></span>
            <h3 className="text-white font-black text-[10px] uppercase tracking-widest">
              Live Ward Feed
            </h3>
          </div>
          <p className="text-slate-500 text-[9px] font-black uppercase tracking-widest">
            Crowdsourced Updates
          </p>
        </div>
        <div className="flex-1 overflow-y-auto custom-scrollbar p-6 space-y-6">
          {recentPosts.length > 0 ? (
            recentPosts.map((item, index) => (
              <div
                key={index}
                className="relative pl-6 border-l-2 border-slate-800"
              >
                <div
                  className={`absolute -left-[5px] top-0 w-2 h-2 rounded-full ${item.status === "delay_reported" ? "bg-amber-500" : "bg-primary"} shadow-[0_0_8px_rgba(0,0,0,0.8)]`}
                ></div>
                <p
                  className={`text-[9px] font-black uppercase tracking-widest ${item.status === "delay_reported" ? "text-amber-500" : "text-primary"} mb-1`}
                >
                  {item.wardId || item.county || item.ward || "Kenya"}
                </p>
                <p className="text-xs text-white font-bold leading-tight mb-2">
                  {item.title}
                </p>
                <div className="flex items-center justify-between">
                  <span className="text-[9px] font-bold text-slate-500 uppercase tracking-widest">
                    {new Date(
                      item.timestamp || Date.now(),
                    ).toLocaleDateString()}
                  </span>
                  <span className="text-[8px] font-black text-slate-400 bg-slate-800 px-1.5 py-0.5 rounded uppercase tracking-widest">
                    {item.status?.replace("_", " ")}
                  </span>
                </div>
              </div>
            ))
          ) : (
            <div className="text-center py-8">
              <p className="text-slate-500 text-xs font-bold">
                No recent activity
              </p>
            </div>
          )}
        </div>
      </aside>
    </div>
  );
}
