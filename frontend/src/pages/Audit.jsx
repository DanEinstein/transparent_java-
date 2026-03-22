import { useState, useEffect } from "react";
import { auditAPI } from "../api/apiService";

export default function Audit() {
  const [audits, setAudits] = useState([]);
  const [loading, setLoading] = useState(true);
  const [typeFilter, setTypeFilter] = useState("");
  const [availableTypes, setAvailableTypes] = useState([]);

  useEffect(() => {
    setLoading(true);
    auditAPI
      .getAudits(typeFilter && typeFilter !== "All" ? { type: typeFilter } : {})
      .then((res) => {
        const data = res.data;
        // Backend returns PaginatedResponse: { success, data: { items: [...], total, ... } }
        let parsedData = [];
        if (Array.isArray(data)) {
          parsedData = data;
        } else if (Array.isArray(data?.data?.items)) {
          parsedData = data.data.items;
        } else if (Array.isArray(data?.data)) {
          parsedData = data.data;
        } else {
          console.warn("Unexpected audit data format:", data);
        }

        setAudits(parsedData);

        // Build the filter dropdown from all available types (on first unfiltered load)
        if (!typeFilter && parsedData.length > 0) {
          const uniqueTypes = [
            ...new Set(parsedData.map((a) => a.type).filter(Boolean)),
          ].sort();
          setAvailableTypes(uniqueTypes);
        }

        setLoading(false);
      })
      .catch((err) => {
        console.error("Audit Sync Error:", err);
        setLoading(false);
      });
  }, [typeFilter]);

  const getProgress = (status) => {
    switch (status) {
      case "completed":
        return 100;
      case "in_progress":
        return 60;
      case "pending":
        return 20;
      default:
        return 0;
    }
  };

  const getTypeClass = (type) => {
    switch (type) {
      case "special":
        return "bg-red-500/10 text-red-500 border-red-500/20";
      case "compliance":
        return "bg-primary/10 text-primary border-primary/20";
      default:
        return "bg-slate-800 text-slate-300 border-slate-700";
    }
  };

  return (
    <div className="flex-1 overflow-y-auto p-8 custom-scrollbar bg-background-dark">
      {/* Summary Stats */}
      <div className="grid grid-cols-1 md:grid-cols-4 gap-6 mb-8">
        <div className="bg-surface-dark border border-slate-800 p-5 rounded-xl shadow-lg">
          <p className="text-slate-400 text-sm mb-1 font-medium">
            Total Audits
          </p>
          <h3 className="text-2xl font-bold text-white">{audits.length}</h3>
        </div>
        <div className="bg-surface-dark border border-slate-800 p-5 rounded-xl shadow-lg">
          <p className="text-slate-400 text-sm mb-1 font-medium">In Progress</p>
          <h3 className="text-2xl font-bold text-blue-500">
            {audits.filter((a) => a.status === "in_progress").length}
          </h3>
        </div>
        <div className="bg-surface-dark border border-slate-800 p-5 rounded-xl shadow-lg">
          <p className="text-slate-400 text-sm mb-1 font-medium">Completed</p>
          <h3 className="text-2xl font-bold text-emerald-500">
            {audits.filter((a) => a.status === "completed").length}
          </h3>
        </div>
        <div className="bg-surface-dark border border-slate-800 p-5 rounded-xl shadow-lg">
          <p className="text-slate-400 text-sm mb-1 font-medium italic">
            Audit Risk Alert
          </p>
          <h3 className="text-2xl font-bold text-rose-500 tracking-tighter">
            {audits.filter((a) => a.type === "special").length} Special
          </h3>
        </div>
      </div>

      {/* Filter Controls */}
      <div className="flex justify-between items-end mb-4">
        <h3 className="text-sm font-black uppercase tracking-widest text-white">
          Audit Records
        </h3>
        <div className="flex items-center gap-3">
          <label className="text-[10px] font-bold text-slate-500 uppercase tracking-widest">
            Filter by Type:
          </label>
          <select
            className="bg-slate-900 border border-slate-700 text-white text-xs font-bold py-2 px-4 rounded-lg focus:outline-none focus:border-primary transition-colors cursor-pointer"
            value={typeFilter}
            onChange={(e) => setTypeFilter(e.target.value)}
          >
            <option value="">ALL TYPES</option>
            {availableTypes.map((type) => (
              <option key={type} value={type}>
                {type.toUpperCase()}
              </option>
            ))}
          </select>
        </div>
      </div>

      {/* Audit Table */}
      <div className="bg-surface-dark border border-slate-800 rounded-xl overflow-hidden shadow-2xl">
        <table className="w-full text-left border-collapse">
          <thead className="bg-slate-900 border-b border-slate-800">
            <tr className="text-slate-500 text-[10px] uppercase font-bold tracking-widest">
              <th className="px-6 py-4">Audit Title</th>
              <th className="px-6 py-4">Type</th>
              <th className="px-6 py-4">Status</th>
              <th className="px-6 py-4">Period</th>
              <th className="px-6 py-4">Findings</th>
              <th className="px-6 py-4 text-right">Assigned To</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-800">
            {loading ? (
              <tr>
                <td
                  colSpan="6"
                  className="text-center py-20 text-slate-500 font-mono text-xs uppercase tracking-widest"
                >
                  Loading Audit Records...
                </td>
              </tr>
            ) : audits.length === 0 ? (
              <tr>
                <td
                  colSpan="6"
                  className="text-center py-20 text-slate-500 font-bold"
                >
                  No audits found{typeFilter ? ` for type "${typeFilter}"` : ""}
                  .
                </td>
              </tr>
            ) : (
              audits.map((audit) => {
                const startDate = audit.startDate
                  ? new Date(audit.startDate).toLocaleDateString()
                  : "N/A";
                const endDate = audit.endDate
                  ? new Date(audit.endDate).toLocaleDateString()
                  : "N/A";
                const period = `${startDate} - ${endDate}`;

                return (
                  <tr
                    key={audit.id || Math.random()}
                    className="hover:bg-slate-800/50 transition-colors group"
                  >
                    <td className="px-6 py-4">
                      <div className="flex flex-col">
                        <p className="text-sm font-bold text-slate-100 group-hover:text-primary transition-colors">
                          {audit.title || "Untitled Audit"}
                        </p>
                        <p className="text-[10px] text-slate-500 mt-1 uppercase tracking-wider font-medium">
                          {audit.description?.substring(0, 80) ||
                            "No description"}
                          ...
                        </p>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <span
                        className={`text-[9px] font-black uppercase px-2 py-0.5 rounded-full border ${getTypeClass(audit.type)}`}
                      >
                        {audit.type || "routine"}
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-col gap-2">
                        <span
                          className={`text-[9px] font-black uppercase px-2 py-0.5 rounded-full border w-fit ${
                            audit.status === "completed"
                              ? "bg-emerald-500/10 text-emerald-500 border-emerald-500/20"
                              : audit.status === "in_progress"
                                ? "bg-blue-500/10 text-blue-500 border-blue-500/20"
                                : "bg-slate-500/10 text-slate-500 border-slate-500/20"
                          }`}
                        >
                          {audit.status || "pending"}
                        </span>
                        <div className="w-32 h-1 bg-slate-800 rounded-full overflow-hidden">
                          <div
                            className={`h-full transition-all duration-1000 ${audit.status === "completed" ? "bg-emerald-500" : audit.status === "in_progress" ? "bg-blue-500" : "bg-slate-500"}`}
                            style={{ width: `${getProgress(audit.status)}%` }}
                          ></div>
                        </div>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      <div className="flex flex-col">
                        <span className="text-sm font-bold text-slate-300">
                          {period}
                        </span>
                        <span className="text-[9px] text-slate-600 uppercase font-black tracking-tighter">
                          Duration
                        </span>
                      </div>
                    </td>
                    <td className="px-6 py-4">
                      {audit.findings && audit.findings.length > 0 ? (
                        <div className="flex flex-col">
                          <span className="text-sm font-bold text-rose-500">
                            {audit.findings.length} Finding(s)
                          </span>
                          <span className="text-[9px] text-slate-600 uppercase font-black tracking-tighter">
                            {audit.recommendations?.length || 0} Recommendations
                          </span>
                        </div>
                      ) : (
                        <span className="text-xs text-slate-500">None yet</span>
                      )}
                    </td>
                    <td className="px-6 py-4 text-right">
                      {audit.assignedTo && audit.assignedTo.length > 0 ? (
                        <div className="flex flex-col items-end">
                          <p className="text-sm font-bold text-white">
                            {audit.assignedTo[0]}
                          </p>
                          {audit.assignedTo.length > 1 && (
                            <p className="text-[9px] text-slate-600 uppercase font-bold">
                              +{audit.assignedTo.length - 1} more
                            </p>
                          )}
                        </div>
                      ) : (
                        <p className="text-xs text-slate-500">Unassigned</p>
                      )}
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
