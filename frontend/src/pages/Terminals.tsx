import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { TerminalAPI } from '../api/endpoints';

export default function Terminals() {
  const [terminals, setTerminals] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    TerminalAPI.getTerminals()
      .then(setTerminals)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div>Loading terminals...</div>;

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Active Terminals</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        {terminals.map((terminal) => (
          <div key={terminal.id} className="bg-white p-6 rounded-lg shadow border border-gray-200">
            <h2 className="text-xl font-semibold mb-2">{terminal.name || `Terminal #${terminal.id}`}</h2>
            <p className="text-gray-600 mb-4">Status: {terminal.status}</p>
            <Link
              to={`/terminals/${terminal.id}`}
              className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700 block text-center"
            >
              Open POS
            </Link>
          </div>
        ))}
        {terminals.length === 0 && <p>No active terminals found.</p>}
      </div>
    </div>
  );
}