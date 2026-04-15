import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { dashboardApi, matchApi } from '../services/api';
import {
  Briefcase,
  FileText,
  Send,
  TrendingUp,
  Trophy,
  Clock,
  RefreshCw,
} from 'lucide-react';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
} from 'recharts';

const PIE_COLORS = ['#2563eb', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6'];

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [topJobs, setTopJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [statsRes, topRes] = await Promise.all([
        dashboardApi.stats(),
        matchApi.top(5),
      ]);
      setStats(statsRes.data);
      setTopJobs(topRes.data.content || []);
    } catch (err) {
      console.error('Dashboard fetch error:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <RefreshCw className="animate-spin text-primary" size={32} />
      </div>
    );
  }

  if (!stats) {
    return (
      <div className="p-8 text-center text-gray-500">
        Failed to load dashboard data. Is the backend running?
      </div>
    );
  }

  const statCards = [
    { label: 'Jobs Scraped', value: stats.totalJobs, icon: Briefcase, color: 'bg-blue-500' },
    { label: 'Matched', value: stats.topMatches, icon: TrendingUp, color: 'bg-green-500' },
    { label: 'Resumes', value: stats.resumesGenerated, icon: FileText, color: 'bg-purple-500' },
    { label: 'Applications', value: stats.totalApplications, icon: Send, color: 'bg-orange-500' },
    { label: 'Interviews', value: stats.interviewCount, icon: Trophy, color: 'bg-emerald-500' },
    { label: 'Offers', value: stats.offerCount, icon: Clock, color: 'bg-pink-500' },
  ];

  const appStatusData = [
    { name: 'Applied', value: stats.appliedCount || 0 },
    { name: 'Interview', value: stats.interviewCount || 0 },
    { name: 'Offer', value: stats.offerCount || 0 },
  ].filter((d) => d.value > 0);

  const topJobsChart = topJobs.map((m) => ({
    name: m.job?.company?.substring(0, 12) || 'Unknown',
    score: parseFloat(m.matchScore) || 0,
  }));

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-8">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
          <p className="text-gray-500 mt-1">Your job search at a glance</p>
        </div>
        <button
          onClick={fetchData}
          className="flex items-center gap-2 px-4 py-2 bg-primary text-white rounded-lg hover:bg-primary-dark transition-colors"
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4 mb-8">
        {statCards.map((card) => (
          <div
            key={card.label}
            className="bg-white rounded-xl shadow-sm border border-gray-100 p-5"
          >
            <div className="flex items-center gap-3">
              <div className={`${card.color} p-2.5 rounded-lg text-white`}>
                <card.icon size={20} />
              </div>
              <div>
                <p className="text-2xl font-bold text-gray-900">{card.value}</p>
                <p className="text-xs text-gray-500">{card.label}</p>
              </div>
            </div>
          </div>
        ))}
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mb-8">
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Top Matched Jobs</h2>
          {topJobsChart.length > 0 ? (
            <ResponsiveContainer width="100%" height={250}>
              <BarChart data={topJobsChart}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
                <XAxis dataKey="name" fontSize={12} />
                <YAxis domain={[0, 100]} fontSize={12} />
                <Tooltip />
                <Bar dataKey="score" fill="#2563eb" radius={[6, 6, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          ) : (
            <p className="text-gray-400 text-center py-12">
              No matches yet. Score jobs first.
            </p>
          )}
        </div>

        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Application Status</h2>
          {appStatusData.length > 0 ? (
            <ResponsiveContainer width="100%" height={250}>
              <PieChart>
                <Pie
                  data={appStatusData}
                  cx="50%"
                  cy="50%"
                  outerRadius={90}
                  dataKey="value"
                  label={({ name, value }) => `${name}: ${value}`}
                >
                  {appStatusData.map((_, i) => (
                    <Cell key={i} fill={PIE_COLORS[i % PIE_COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          ) : (
            <p className="text-gray-400 text-center py-12">
              No applications tracked yet.
            </p>
          )}
        </div>
      </div>

      {topJobs.length > 0 && (
        <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Top Matches</h2>
          <div className="space-y-3">
            {topJobs.map((match) => (
              <Link
                key={match.jobId}
                to={`/jobs/${match.jobId}`}
                className="flex items-center justify-between p-4 rounded-lg border border-gray-100 hover:border-primary/30 hover:bg-blue-50/50 transition-colors"
              >
                <div>
                  <p className="font-medium text-gray-900">
                    {match.job?.role || 'Unknown Role'}
                  </p>
                  <p className="text-sm text-gray-500">{match.job?.company}</p>
                </div>
                <div className="flex items-center gap-3">
                  <span className="text-sm text-gray-400">
                    {match.job?.location}
                  </span>
                  <span
                    className={`px-3 py-1 rounded-full text-sm font-semibold ${
                      match.matchScore >= 70
                        ? 'bg-green-100 text-green-700'
                        : match.matchScore >= 40
                        ? 'bg-yellow-100 text-yellow-700'
                        : 'bg-gray-100 text-gray-600'
                    }`}
                  >
                    {parseFloat(match.matchScore).toFixed(0)}%
                  </span>
                </div>
              </Link>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
