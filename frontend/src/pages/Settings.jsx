import { useState, useEffect } from 'react';
import { userApi, matchApi } from '../services/api';
import { Settings as SettingsIcon, Save, Plus, X, RefreshCw, User, Briefcase, Zap } from 'lucide-react';

export default function Settings() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [rescoring, setRescoring] = useState(false);
  const [saved, setSaved] = useState(false);

  const [newRole, setNewRole] = useState('');
  const [newLocation, setNewLocation] = useState('');
  const [newSkill, setNewSkill] = useState('');

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await userApi.getProfile();
        setProfile(res.data);
      } catch (err) {
        console.error('Failed to load profile:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchProfile();
  }, []);

  const updateField = (field, value) => {
    setProfile({ ...profile, [field]: value });
  };

  const updatePref = (key, value) => {
    setProfile({
      ...profile,
      preferences: { ...profile.preferences, [key]: value },
    });
  };

  const addTag = (key, value, setter) => {
    if (value.trim()) {
      const current = profile.preferences?.[key] || [];
      if (!current.includes(value.trim())) {
        updatePref(key, [...current, value.trim()]);
      }
      setter('');
    }
  };

  const removeTag = (key, index) => {
    const current = profile.preferences?.[key] || [];
    updatePref(key, current.filter((_, i) => i !== index));
  };

  const handleSave = async () => {
    setSaving(true);
    try {
      const res = await userApi.updateProfile({
        name: profile.name,
        experienceYears: profile.experienceYears,
        experienceLevel: profile.experienceLevel,
        city: profile.city,
        desiredSalaryMin: profile.desiredSalaryMin,
        desiredSalaryMax: profile.desiredSalaryMax,
        jobTypes: profile.jobTypes,
        summary: profile.summary,
        linkedinUrl: profile.linkedinUrl,
        githubUrl: profile.githubUrl,
        preferences: profile.preferences,
      });
      setProfile(res.data);
      setSaved(true);
      setTimeout(() => setSaved(false), 2000);
    } catch (err) {
      console.error('Failed to save profile:', err);
      alert('Failed to save. Check console for details.');
    } finally {
      setSaving(false);
    }
  };

  const handleRescore = async () => {
    setRescoring(true);
    try {
      const res = await matchApi.rescoreAll();
      alert(`Rescore complete! ${res.data.jobsRescored} jobs updated with new preferences.`);
    } catch (err) {
      console.error('Rescore failed:', err);
    } finally {
      setRescoring(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <RefreshCw className="animate-spin text-primary" size={32} />
      </div>
    );
  }

  if (!profile) return <div className="p-8 text-gray-500">Failed to load profile.</div>;

  const prefs = profile.preferences || {};

  const TagInput = ({ label, prefKey, value, onChange, placeholder }) => (
    <div>
      <label className="block text-sm font-medium text-gray-700 mb-2">{label}</label>
      <div className="flex flex-wrap gap-2 mb-2">
        {(prefs[prefKey] || []).map((item, i) => (
          <span key={i} className="inline-flex items-center gap-1 px-3 py-1.5 bg-primary/10 text-primary rounded-full text-sm">
            {item}
            <button onClick={() => removeTag(prefKey, i)} className="hover:text-red-500 transition-colors"><X size={14} /></button>
          </span>
        ))}
      </div>
      <div className="flex gap-2">
        <input type="text" value={value} onChange={(e) => onChange(e.target.value)}
          onKeyDown={(e) => e.key === 'Enter' && (e.preventDefault(), addTag(prefKey, value, onChange))}
          placeholder={placeholder}
          className="flex-1 px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
        <button onClick={() => addTag(prefKey, value, onChange)} className="px-3 py-2 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors">
          <Plus size={16} />
        </button>
      </div>
    </div>
  );

  return (
    <div className="p-8 max-w-2xl">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Settings</h1>
          <p className="text-gray-500 mt-1">Configure your profile and matching preferences</p>
        </div>
        <div className="flex gap-2">
          <button onClick={handleRescore} disabled={rescoring}
            className="flex items-center gap-2 px-4 py-2 bg-green-600 text-white rounded-lg hover:bg-green-700 disabled:opacity-50 transition-colors">
            <Zap size={16} />{rescoring ? 'Rescoring...' : 'Rescore Jobs'}
          </button>
          <button onClick={handleSave} disabled={saving}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-white transition-colors ${
              saved ? 'bg-green-600' : 'bg-primary hover:bg-primary-dark'
            } disabled:opacity-50`}>
            <Save size={16} />{saving ? 'Saving...' : saved ? 'Saved!' : 'Save'}
          </button>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 space-y-5 mb-6">
        <div className="flex items-center gap-3 pb-4 border-b border-gray-100">
          <div className="bg-blue-100 p-2.5 rounded-lg text-primary"><User size={20} /></div>
          <h2 className="font-semibold text-gray-900">Your Profile</h2>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Name</label>
            <input type="text" value={profile.name || ''} onChange={(e) => updateField('name', e.target.value)}
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">City</label>
            <input type="text" value={profile.city || ''} onChange={(e) => updateField('city', e.target.value)}
              placeholder="e.g. San Francisco, CA"
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
        </div>

        <div className="grid grid-cols-3 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Experience (years)</label>
            <input type="number" value={profile.experienceYears || ''} onChange={(e) => updateField('experienceYears', parseInt(e.target.value) || null)}
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Experience Level</label>
            <select value={profile.experienceLevel || ''} onChange={(e) => updateField('experienceLevel', e.target.value)}
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary">
              <option value="">Select...</option>
              <option value="junior">Junior</option>
              <option value="mid">Mid-Level</option>
              <option value="senior">Senior</option>
              <option value="lead">Lead</option>
              <option value="principal">Principal</option>
            </select>
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Job Type</label>
            <select value={(profile.jobTypes || [])[0] || 'full-time'} onChange={(e) => updateField('jobTypes', [e.target.value])}
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary">
              <option value="full-time">Full-time</option>
              <option value="contract">Contract</option>
              <option value="part-time">Part-time</option>
            </select>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Desired Min Salary ($)</label>
            <input type="number" value={profile.desiredSalaryMin || ''} onChange={(e) => updateField('desiredSalaryMin', parseInt(e.target.value) || null)}
              placeholder="e.g. 150000"
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">Desired Max Salary ($)</label>
            <input type="number" value={profile.desiredSalaryMax || ''} onChange={(e) => updateField('desiredSalaryMax', parseInt(e.target.value) || null)}
              placeholder="e.g. 250000"
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-gray-700 mb-1">Professional Summary</label>
          <textarea value={profile.summary || ''} onChange={(e) => updateField('summary', e.target.value)}
            rows={3} placeholder="Brief summary of your experience..."
            className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
        </div>

        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">LinkedIn URL</label>
            <input type="url" value={profile.linkedinUrl || ''} onChange={(e) => updateField('linkedinUrl', e.target.value)}
              placeholder="https://linkedin.com/in/..."
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1">GitHub URL</label>
            <input type="url" value={profile.githubUrl || ''} onChange={(e) => updateField('githubUrl', e.target.value)}
              placeholder="https://github.com/..."
              className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm focus:outline-none focus:ring-2 focus:ring-primary/20 focus:border-primary" />
          </div>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-100 p-6 space-y-5">
        <div className="flex items-center gap-3 pb-4 border-b border-gray-100">
          <div className="bg-primary/10 p-2.5 rounded-lg text-primary"><Briefcase size={20} /></div>
          <div>
            <h2 className="font-semibold text-gray-900">Job Matching Preferences</h2>
            <p className="text-sm text-gray-500">Used to score and rank jobs. Click "Rescore Jobs" after saving changes.</p>
          </div>
        </div>

        <TagInput label="Preferred Roles" prefKey="roles" value={newRole} onChange={setNewRole} placeholder="e.g. Backend Engineer" />
        <TagInput label="Preferred Locations" prefKey="locations" value={newLocation} onChange={setNewLocation} placeholder="e.g. New York, NY" />
        <TagInput label="Skills" prefKey="skills" value={newSkill} onChange={setNewSkill} placeholder="e.g. Kubernetes" />
      </div>
    </div>
  );
}
