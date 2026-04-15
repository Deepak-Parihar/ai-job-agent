import { useEffect, useState } from 'react';
import { resumeApi } from '../services/api';
import { FileText, Download, RefreshCw } from 'lucide-react';

export default function Resumes() {
  const [resumes, setResumes] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchResumes = async () => {
      try {
        const res = await resumeApi.list();
        setResumes(res.data);
      } catch (err) {
        console.error('Failed to fetch resumes:', err);
      } finally {
        setLoading(false);
      }
    };
    fetchResumes();
  }, []);

  const handleDownload = async (id) => {
    try {
      const res = await resumeApi.downloadPdf(id);
      const url = window.URL.createObjectURL(new Blob([res.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', `resume_${id}.pdf`);
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      console.error('Download failed:', err);
      alert('PDF not available for this resume');
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <RefreshCw className="animate-spin text-primary" size={32} />
      </div>
    );
  }

  return (
    <div className="p-8">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-gray-900">Resume Manager</h1>
          <p className="text-gray-500 mt-1">View and download generated resumes</p>
        </div>
      </div>

      {resumes.length === 0 ? (
        <div className="text-center py-20">
          <FileText size={48} className="mx-auto mb-4 text-gray-300" />
          <p className="text-lg text-gray-400">No resumes generated yet</p>
          <p className="text-sm text-gray-400 mt-1">
            Resume generation will be available in Phase 2 (AI integration)
          </p>
          <div className="mt-6 bg-blue-50 rounded-xl p-6 max-w-md mx-auto text-left">
            <h3 className="font-semibold text-blue-900 mb-2">Coming in Phase 2</h3>
            <ul className="text-sm text-blue-700 space-y-1">
              <li>- AI-tailored resumes per job</li>
              <li>- LaTeX to PDF generation</li>
              <li>- ATS score optimization</li>
              <li>- Multiple resume templates</li>
            </ul>
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {resumes.map((resume) => (
            <div
              key={resume.id}
              className="bg-white rounded-xl shadow-sm border border-gray-100 p-5"
            >
              <div className="flex items-start gap-3 mb-4">
                <div className="bg-purple-100 p-2.5 rounded-lg text-purple-600">
                  <FileText size={20} />
                </div>
                <div className="flex-1 min-w-0">
                  <p className="font-medium text-gray-900 truncate">
                    {resume.label || `Resume #${resume.id}`}
                  </p>
                  <p className="text-xs text-gray-500 mt-1">
                    {resume.createdAt
                      ? new Date(resume.createdAt).toLocaleDateString()
                      : 'Unknown date'}
                  </p>
                </div>
              </div>

              {resume.atsScore && (
                <div className="mb-3">
                  <div className="flex items-center justify-between text-xs text-gray-500 mb-1">
                    <span>ATS Score</span>
                    <span className="font-medium">{resume.atsScore}%</span>
                  </div>
                  <div className="w-full bg-gray-100 rounded-full h-2">
                    <div
                      className="bg-green-500 h-2 rounded-full"
                      style={{ width: `${resume.atsScore}%` }}
                    />
                  </div>
                </div>
              )}

              {resume.pdfPath && (
                <button
                  onClick={() => handleDownload(resume.id)}
                  className="w-full flex items-center justify-center gap-2 px-4 py-2 bg-primary text-white rounded-lg hover:bg-primary-dark transition-colors text-sm"
                >
                  <Download size={14} />
                  Download PDF
                </button>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
