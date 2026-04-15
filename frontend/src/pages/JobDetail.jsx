import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { jobsApi, applicationsApi } from '../services/api';
import {
  ArrowLeft, Building2, MapPin, DollarSign, ExternalLink, Calendar,
  Send, RefreshCw, CheckCircle, Award, TrendingUp, AlertCircle,
} from 'lucide-react';

export default function JobDetail() {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [applying, setApplying] = useState(false);
  const [applied, setApplied] = useState(false);

  useEffect(() => {
    const fetchJob = async () => {
      try {
        const res = await jobsApi.get(id);
        setJob(res.data);
      } catch (err) {
        console.error('Failed to fetch job:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchJob();
  }, [id]);

  const handleApply = async () => {
    setApplying(true);
    try {
      await applicationsApi.create({
        jobId: parseInt(id),
        method: 'manual',
        notes: 'Applied from dashboard',
      });
      setApplied(true);
    } catch (err) {
      if (err.response?.status === 409) {
        setApplied(true);
      } else {
        console.error('Failed to create application:', err);
        alert(err.response?.data?.error || 'Failed to track application');
      }
    } finally {
      setApplying(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <RefreshCw className="animate-spin text-primary" size={32} />
      </div>
    );
  }

  if (!job) return <div className="p-8 text-center text-gray-500">Job not found.</div>;

  const formatSalary = (min, max) => {
    if (!min && !max) return null;
    const fmt = (n) => `$${(n / 1000).toFixed(0)}k`;
    if (min && max) return `${fmt(min)} – ${fmt(max)}`;
    if (min) return `From ${fmt(min)}`;
    return `Up to ${fmt(max)}`;
  };

  const score = job.matchScore ? parseFloat(job.matchScore) : null;

  return (
    <div className="p-8 max-w-4xl">
      <Link to="/jobs" className="inline-flex items-center gap-1 text-sm text-gray-500 hover:text-primary mb-6">
        <ArrowLeft size={16} /> Back to Jobs
      </Link>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-8">
        <div className="flex items-start justify-between mb-6">
          <div>
            <h1 className="text-2xl font-bold text-gray-900">{job.role}</h1>
            <div className="flex flex-wrap items-center gap-4 mt-3 text-gray-500">
              <span className="flex items-center gap-1.5"><Building2 size={16} />{job.company}</span>
              {job.location && <span className="flex items-center gap-1.5"><MapPin size={16} />{job.location}</span>}
              {job.postedDate && (
                <span className="flex items-center gap-1.5">
                  <Calendar size={16} />{new Date(job.postedDate).toLocaleDateString()}
                </span>
              )}
              {job.experienceLevel && (
                <span className="flex items-center gap-1.5"><Award size={16} />{job.experienceLevel}</span>
              )}
            </div>
          </div>
          <div className="flex items-center gap-2">
            {job.remoteType && (
              <span className={`px-3 py-1.5 rounded-full text-sm font-medium ${
                job.remoteType === 'remote' ? 'bg-green-100 text-green-700'
                  : job.remoteType === 'hybrid' ? 'bg-yellow-100 text-yellow-700'
                  : 'bg-gray-100 text-gray-600'
              }`}>{job.remoteType}</span>
            )}
            {job.jobType && job.jobType !== 'full-time' && (
              <span className="px-3 py-1.5 rounded-full text-sm font-medium bg-purple-100 text-purple-700">
                {job.jobType}
              </span>
            )}
          </div>
        </div>

        {formatSalary(job.salaryMin, job.salaryMax) && (
          <div className="flex items-center gap-2 mb-6 text-lg font-semibold text-green-600">
            <DollarSign size={20} />{formatSalary(job.salaryMin, job.salaryMax)}
          </div>
        )}

        {score !== null && (
          <div className="mb-6 bg-gray-50 rounded-xl p-5 border border-gray-100">
            <div className="flex items-center gap-3 mb-3">
              <TrendingUp size={20} className="text-primary" />
              <h3 className="font-semibold text-gray-900">Match Score</h3>
              <span className={`px-3 py-1 rounded-full text-sm font-bold ${
                score >= 70 ? 'bg-green-100 text-green-700'
                  : score >= 40 ? 'bg-yellow-100 text-yellow-700'
                  : 'bg-red-100 text-red-600'
              }`}>{score.toFixed(0)}%</span>
            </div>
            <div className="w-full bg-gray-200 rounded-full h-2.5 mb-3">
              <div className={`h-2.5 rounded-full ${
                score >= 70 ? 'bg-green-500' : score >= 40 ? 'bg-yellow-500' : 'bg-red-400'
              }`} style={{ width: `${Math.min(score, 100)}%` }} />
            </div>
            {job.matchReasons && job.matchReasons.length > 0 && (
              <ul className="space-y-1">
                {job.matchReasons.map((reason, i) => (
                  <li key={i} className="text-sm text-gray-600 flex items-start gap-2">
                    <span className={`mt-0.5 ${reason.includes('under') || reason.includes('below') ? 'text-orange-500' : 'text-green-500'}`}>
                      {reason.includes('under') || reason.includes('below') ? <AlertCircle size={14} /> : <CheckCircle size={14} />}
                    </span>
                    {reason}
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}

        <div className="flex gap-3 mb-8">
          {applied ? (
            <button disabled className="flex items-center gap-2 px-6 py-2.5 bg-green-600 text-white rounded-lg">
              <CheckCircle size={18} /> Application Tracked
            </button>
          ) : (
            <button onClick={handleApply} disabled={applying}
              className="flex items-center gap-2 px-6 py-2.5 bg-primary text-white rounded-lg hover:bg-primary-dark disabled:opacity-50 transition-colors">
              <Send size={18} />{applying ? 'Tracking...' : 'Track Application'}
            </button>
          )}
          {job.url && (
            <a href={job.url} target="_blank" rel="noopener noreferrer"
              className="flex items-center gap-2 px-6 py-2.5 border border-gray-200 rounded-lg text-gray-700 hover:bg-gray-50 transition-colors">
              <ExternalLink size={18} /> View Original
            </a>
          )}
        </div>

        <div className="border-t border-gray-100 pt-6">
          <h2 className="text-lg font-semibold text-gray-900 mb-4">Job Description</h2>
          <div className="prose prose-gray max-w-none text-gray-600 leading-relaxed whitespace-pre-line">
            {job.description}
          </div>
        </div>
      </div>
    </div>
  );
}
