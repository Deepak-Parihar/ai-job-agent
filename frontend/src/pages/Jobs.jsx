import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { jobsApi, matchApi } from '../services/api';
import {
  Search,
  MapPin,
  Building2,
  DollarSign,
  RefreshCw,
  Zap,
  ChevronLeft,
  ChevronRight,
  Briefcase,
  Filter,
  Award,
} from 'lucide-react';

export default function Jobs() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [scraping, setScraping] = useState(false);
  const [scoring, setScoring] = useState(false);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState({
    company: '', role: '', location: '',
    remoteType: '', experienceLevel: '', salaryMin: '',
  });

  const fetchJobs = async (pageNum = 0) => {
    setLoading(true);
    try {
      const params = { page: pageNum, size: 10, sort: 'createdAt,desc' };
      if (filters.company) params.company = filters.company;
      if (filters.role) params.role = filters.role;
      if (filters.location) params.location = filters.location;
      if (filters.remoteType) params.remoteType = filters.remoteType;
      if (filters.experienceLevel) params.experienceLevel = filters.experienceLevel;
      if (filters.salaryMin) params.salaryMin = parseInt(filters.salaryMin);

      const res = await jobsApi.list(params);
      setJobs(res.data.content || []);
      setTotalPages(res.data.totalPages || 0);
      setPage(pageNum);
    } catch (err) {
      console.error('Failed to fetch jobs:', err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchJobs();
  }, []);

  const handleScrape = async () => {
    setScraping(true);
    try {
      const res = await jobsApi.scrape();
      alert(`Scrape complete! ${res.data.jobsAdded} new jobs added.`);
      fetchJobs();
    } catch (err) {
      console.error('Scrape failed:', err);
    } finally {
      setScraping(false);
    }
  };

  const handleScoreBatch = async () => {
    setScoring(true);
    try {
      const res = await matchApi.scoreBatch();
      alert(`Scoring complete! ${res.data.jobsScored} jobs scored.`);
    } catch (err) {
      console.error('Scoring failed:', err);
    } finally {
      setScoring(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    fetchJobs(0);
  };

  const clearFilters = () => {
    setFilters({ company: '', role: '', location: '', remoteType: '', experienceLevel: '', salaryMin: '' });
    fetchJobs(0);
  };

  const formatSalary = (min, max) => {
    if (!min && !max) return null;
    const fmt = (n) => `$${(n / 1000).toFixed(0)}k`;
    if (min && max) return `${fmt(min)} – ${fmt(max)}`;
    if (min) return `From ${fmt(min)}`;
    return `Up to ${fmt(max)}`;
  };

  const activeFilterCount = Object.values(filters).filter(Boolean).length;

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Job Feed</h1>
          <p className="text-gray-500 mt-1">Browse and filter scraped jobs</p>
        </div>
        <div className="flex gap-2">
          <button
            onClick={handleScoreBatch}
            disabled={scoring}
            className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 transition-colors"
          >
            <Zap size={16} />
            {scoring ? 'Scoring...' : 'Score All'}
          </button>
          <button
            onClick={handleScrape}
            disabled={scraping}
            className="flex items-center gap-2 px-4 py-2 bg-primary text-white rounded-lg hover:bg-primary-dark disabled:opacity-50 transition-colors"
          >
            <RefreshCw size={16} className={scraping ? 'animate-spin' : ''} />
            {scraping ? 'Scraping...' : 'Scrape Jobs'}
          </button>
        </div>
      </div>

      <form onSubmit={handleSearch} className="bg-white rounded-xl shadow-sm border border-gray-100 p-4 mb-6">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
          <div className="relative">
            <Building2 size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input type="text" placeholder="Company..." value={filters.company}
              onChange={(e) => setFilters({ ...filters, company: e.target.value })}
              className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div className="relative">
            <Search size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input type="text" placeholder="Role..." value={filters.role}
              onChange={(e) => setFilters({ ...filters, role: e.target.value })}
              className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div className="relative">
            <MapPin size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
            <input type="text" placeholder="Location..." value={filters.location}
              onChange={(e) => setFilters({ ...filters, location: e.target.value })}
              className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div className="flex gap-2">
            <button type="submit"
              className="flex-1 bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary-dark transition-colors text-sm font-medium">
              Search
            </button>
            <button type="button" onClick={() => setShowFilters(!showFilters)}
              className={`px-3 py-2 border rounded-lg transition-colors text-sm ${
                activeFilterCount > 0 ? 'border-primary bg-primary/5 text-primary' : 'border-gray-200 text-gray-500 hover:bg-gray-50'
              }`}>
              <Filter size={16} />
            </button>
          </div>
        </div>

        {showFilters && (
          <div className="grid grid-cols-1 md:grid-cols-3 gap-3 mt-3 pt-3 border-t border-gray-100">
            <select value={filters.remoteType}
              onChange={(e) => setFilters({ ...filters, remoteType: e.target.value })}
              className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20">
              <option value="">All Work Types</option>
              <option value="remote">Remote</option>
              <option value="hybrid">Hybrid</option>
              <option value="onsite">Onsite</option>
            </select>
            <select value={filters.experienceLevel}
              onChange={(e) => setFilters({ ...filters, experienceLevel: e.target.value })}
              className="px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20">
              <option value="">All Experience Levels</option>
              <option value="junior">Junior</option>
              <option value="mid">Mid-Level</option>
              <option value="senior">Senior</option>
              <option value="lead">Lead</option>
            </select>
            <div className="relative">
              <DollarSign size={16} className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400" />
              <input type="number" placeholder="Min salary..." value={filters.salaryMin}
                onChange={(e) => setFilters({ ...filters, salaryMin: e.target.value })}
                className="w-full pl-9 pr-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20" />
            </div>
            {activeFilterCount > 0 && (
              <button type="button" onClick={clearFilters}
                className="text-sm text-red-500 hover:text-red-700 transition-colors">
                Clear all filters
              </button>
            )}
          </div>
        )}
      </form>

      {loading ? (
        <div className="flex justify-center py-20">
          <RefreshCw className="animate-spin text-primary" size={32} />
        </div>
      ) : jobs.length === 0 ? (
        <div className="text-center py-20 text-gray-400">
          <Briefcase size={48} className="mx-auto mb-4 opacity-50" />
          <p className="text-lg">No jobs found</p>
          <p className="text-sm mt-1">Try scraping jobs or adjusting your filters</p>
        </div>
      ) : (
        <>
          <div className="space-y-3">
            {jobs.map((job) => (
              <Link key={job.id} to={`/jobs/${job.id}`}
                className="block bg-white rounded-xl shadow-sm border border-gray-100 p-5 hover:border-primary/30 hover:shadow-md transition-all">
                <div className="flex items-start justify-between">
                  <div className="flex-1">
                    <h3 className="font-semibold text-gray-900 text-lg">{job.role}</h3>
                    <div className="flex flex-wrap items-center gap-3 mt-2 text-sm text-gray-500">
                      <span className="flex items-center gap-1"><Building2 size={14} />{job.company}</span>
                      {job.location && <span className="flex items-center gap-1"><MapPin size={14} />{job.location}</span>}
                      {formatSalary(job.salaryMin, job.salaryMax) && (
                        <span className="flex items-center gap-1"><DollarSign size={14} />{formatSalary(job.salaryMin, job.salaryMax)}</span>
                      )}
                      {job.experienceLevel && (
                        <span className="flex items-center gap-1"><Award size={14} />{job.experienceLevel}</span>
                      )}
                    </div>
                    {job.description && (
                      <p className="text-sm text-gray-400 mt-2 line-clamp-2">{job.description}</p>
                    )}
                  </div>
                  <div className="flex items-center gap-2 ml-4 shrink-0">
                    {job.remoteType && (
                      <span className={`px-2.5 py-1 rounded-full text-xs font-medium ${
                        job.remoteType === 'remote' ? 'bg-green-100 text-green-700'
                          : job.remoteType === 'hybrid' ? 'bg-yellow-100 text-yellow-700'
                          : 'bg-gray-100 text-gray-600'
                      }`}>{job.remoteType}</span>
                    )}
                    {job.jobType && job.jobType !== 'full-time' && (
                      <span className="px-2.5 py-1 rounded-full text-xs font-medium bg-purple-100 text-purple-700">
                        {job.jobType}
                      </span>
                    )}
                  </div>
                </div>
              </Link>
            ))}
          </div>

          {totalPages > 1 && (
            <div className="flex items-center justify-center gap-2 mt-6">
              <button onClick={() => fetchJobs(page - 1)} disabled={page === 0}
                className="p-2 rounded-lg border border-gray-200 disabled:opacity-30 hover:bg-gray-50">
                <ChevronLeft size={16} />
              </button>
              <span className="text-sm text-gray-500 px-3">Page {page + 1} of {totalPages}</span>
              <button onClick={() => fetchJobs(page + 1)} disabled={page >= totalPages - 1}
                className="p-2 rounded-lg border border-gray-200 disabled:opacity-30 hover:bg-gray-50">
                <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
