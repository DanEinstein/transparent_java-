import { useState, useEffect } from "react";
import { reportsAPI, registryAPI } from "../api/apiService";

export default function Reports() {
  const [blacklisted, setBlacklisted] = useState([]);
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    // Fetch both blacklisted contractors and reports in parallel
    Promise.all([
      registryAPI.getBlacklistedContractors(),
      reportsAPI.getReports(),
    ])
      .then(([blacklistRes, reportsRes]) => {
        // Blacklisted: ApiResponse<List<...>> → data.data = the array
        const blacklistData = blacklistRes.data?.data;
        setBlacklisted(Array.isArray(blacklistData) ? blacklistData : []);

        // Reports: PaginatedResponse → data.data.items = the array
        const reportsData = reportsRes.data?.data?.items;
        setReports(Array.isArray(reportsData) ? reportsData : []);

        setLoading(false);
      })
      .catch((err) => {
        console.error("Failed to fetch reports/blacklist:", err);
        setLoading(false);
      });
  }, []);

  const avgTrustScore =
    blacklisted.length > 0
      ? (
          blacklisted.reduce(
            (acc, c) => acc + (c.trust_score || c.complianceScore || 0),
            0,
          ) / blacklisted.length
        ).toFixed(0)
      : 0;

  if (loading) {
    return (
      <div className="flex-1 overflow-y-auto p-8 flex items-center justify-center bg-background-dark">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary"></div>
      </div>
    );
  }

  return (
    <div className="flex-1 overflow-y-auto p-8 space-y-8 custom-scrollbar bg-background-dark text-slate-200">
      {/* Page Title */}
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-black text-white tracking-tight">
            Reports & Blacklisted Contractors
          </h1>
          <p className="text-slate-500 font-medium mt-1 uppercase tracking-widest text-xs">
            Identity Control Module — Active Suspensions based on Civic Feed &
            Audit Alerts
          </p>
        </div>
        <button className="flex items-center gap-2 bg-rose-600 hover:bg-rose-700 text-white font-bold px-4 py-2 rounded-lg transition-all shadow-lg">
          <span className="material-symbols-outlined text-xl">download</span>
          <span>Export PDF Report</span>
        </button>
      </div>

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="bg-surface-dark border border-slate-800 rounded-xl p-6 shadow-sm">
          <div className="flex justify-between items-start mb-4">
            <div className="p-2 bg-rose-500/10 rounded-lg text-rose-500">
              <span className="material-symbols-outlined">group_remove</span>
            </div>
          </div>
          <p className="text-slate-500 text-[10px] font-black uppercase tracking-widest">
            Active Suspensions
          </p>
          <p className="text-4xl font-black mt-1 text-white">
            {blacklisted.length}
          </p>
        </div>
        <div className="bg-surface-dark border border-slate-800 rounded-xl p-6 shadow-sm">
          <div className="flex justify-between items-start mb-4">
            <div className="p-2 bg-amber-500/10 rounded-lg text-amber-500">
              <span className="material-symbols-outlined">warning</span>
            </div>
          </div>
          <p className="text-slate-500 text-[10px] font-black uppercase tracking-widest">
            Average Trust Score
          </p>
          <p className="text-4xl font-black mt-1 text-white">
            {avgTrustScore} / 100
          </p>
        </div>
        <div className="bg-surface-dark border border-slate-800 rounded-xl p-6 shadow-sm">
          <div className="flex justify-between items-start mb-4">
            <div className="p-2 bg-primary/10 rounded-lg text-primary">
              <span className="material-symbols-outlined">policy</span>
            </div>
          </div>
          <p className="text-slate-500 text-[10px] font-black uppercase tracking-widest">
            Total Reports
          </p>
          <p className="text-4xl font-black mt-1 text-white">
            {reports.length}
          </p>
        </div>
      </div>

      {/* Blacklisted Contractors Table */}
      {blacklisted.length > 0 && (
        <div className="bg-surface-dark border border-slate-800 rounded-xl overflow-hidden shadow-2xl">
          <div className="p-6 border-b border-slate-800 flex justify-between items-center bg-slate-900/50">
            <h2 className="text-sm font-black uppercase tracking-widest text-white">
              Blacklisted Contractors
            </h2>
            <span className="text-xs text-rose-500 font-bold uppercase tracking-widest">
              {blacklisted.length} Suspended
            </span>
          </div>
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-slate-900 border-b border-slate-800">
                  <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                    Contractor
                  </th>
                  <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                    KRA PIN
                  </th>
                  <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                    Trust Score
                  </th>
                  <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                    Reason
                  </th>
                  <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                    Status
                  </th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-800">
                {blacklisted.map((contractor, idx) => (
                  <tr
                    key={contractor.id || idx}
                    className="hover:bg-slate-800/50 transition-colors"
                  >
                    <td className="px-6 py-4">
                      <div className="flex items-center gap-3">
                        <div className="size-8 rounded bg-rose-500/10 flex items-center justify-center text-rose-500 font-bold text-xs">
                          {contractor.name?.substring(0, 2).toUpperCase() ||
                            "??"}
                        </div>
                        <p className="text-sm font-bold text-white">
                          {contractor.name}
                        </p>
                      </div>
                    </td>
                    <td className="px-6 py-4 font-mono text-xs text-slate-300">
                      {contractor.kraPin || contractor.kra_pin || "N/A"}
                    </td>
                    <td className="px-6 py-4">
                      <span className="text-sm font-bold text-rose-500">
                        {contractor.trust_score ||
                          contractor.complianceScore ||
                          0}
                        /100
                      </span>
                    </td>
                    <td className="px-6 py-4 text-xs text-slate-400">
                      {contractor.blacklistReason ||
                        contractor.blacklist_reason ||
                        "Not specified"}
                    </td>
                    <td className="px-6 py-4">
                      <span className="inline-flex items-center px-2 py-1 rounded border bg-rose-500/10 text-rose-500 border-rose-500/20 text-[9px] font-black uppercase tracking-widest">
                        Blacklisted
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Reports Table */}
      <div className="bg-surface-dark border border-slate-800 rounded-xl overflow-hidden shadow-2xl">
        <div className="p-6 border-b border-slate-800 flex justify-between items-center bg-slate-900/50">
          <h2 className="text-sm font-black uppercase tracking-widest text-white">
            All Reports
          </h2>
          <span className="text-xs text-slate-500 font-bold uppercase tracking-widest">
            {reports.length} Report(s)
          </span>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-left border-collapse">
            <thead>
              <tr className="bg-slate-900 border-b border-slate-800">
                <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                  Report Title
                </th>
                <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                  Type
                </th>
                <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                  Period
                </th>
                <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                  Status
                </th>
                <th className="px-6 py-4 text-[10px] font-black text-slate-500 uppercase tracking-widest">
                  Generated
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-800">
              {reports.length > 0 ? (
                reports.map((report, idx) => (
                  <tr
                    key={report.id || idx}
                    className="hover:bg-slate-800/50 transition-colors"
                  >
                    <td className="px-6 py-4">
                      <div className="font-bold text-white">
                        {report.title || "Untitled Report"}
                      </div>
                      <div className="text-[10px] text-slate-500 uppercase tracking-widest mt-1">
                        ID: {report.id}
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <span className="inline-flex items-center px-2 py-1 rounded border bg-primary/10 text-primary border-primary/20 text-[9px] font-black uppercase tracking-widest">
                        {report.type || "summary"}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-slate-300">
                      {report.period || "N/A"}
                    </td>
                    <td className="px-6 py-4">
                      <span
                        className={`inline-flex items-center px-2 py-1 rounded border text-[9px] font-black uppercase tracking-widest ${
                          report.status === "published"
                            ? "bg-emerald-500/10 text-emerald-500 border-emerald-500/20"
                            : report.status === "draft"
                              ? "bg-amber-500/10 text-amber-500 border-amber-500/20"
                              : "bg-slate-500/10 text-slate-500 border-slate-500/20"
                        }`}
                      >
                        {report.status || "draft"}
                      </span>
                    </td>
                    <td className="px-6 py-4 text-sm text-slate-400 font-mono">
                      {report.generatedAt
                        ? new Date(report.generatedAt).toLocaleDateString()
                        : "N/A"}
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td
                    colSpan="5"
                    className="text-center py-12 text-slate-500 text-sm font-bold"
                  >
                    No reports available in the database.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
