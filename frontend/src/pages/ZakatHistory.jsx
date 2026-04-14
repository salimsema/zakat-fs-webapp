import { useEffect, useState } from 'react';
import api from '../api/axios';
import { Card, Badge } from '../components/ui';

const formatINR = (val) => {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(val || 0);
};

const ZakatHistory = () => {
  const [calculations, setCalculations] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/api/zakat/history').then(res => setCalculations(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-600"></div></div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Zakat History</h1>

      {calculations.length === 0 ? (
        <Card>
          <p className="text-gray-500 text-center py-12">No Zakat calculations yet</p>
        </Card>
      ) : (
        <div className="space-y-4">
          {calculations.map((calc) => (
            <Card key={calc.id}>
              <div className="flex items-center justify-between mb-4">
                <div>
                  <h3 className="text-lg font-semibold text-gray-900">Hijri {calc.hijriYear}</h3>
                  <p className="text-sm text-gray-500">{calc.calculationDate}</p>
                </div>
                <Badge variant={calc.status === 'SETUP' ? 'info' : calc.status === 'PAID' ? 'success' : 'warning'}>
                  {calc.status}
                </Badge>
              </div>
              <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                <div>
                  <p className="text-sm text-gray-500">Zakatable Wealth</p>
                  <p className="font-medium">{formatINR(calc.totalZakatableWealth)}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-500">Nisab</p>
                  <p className="font-medium">{formatINR(calc.nisabThreshold)}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-500">Zakat Owed</p>
                  <p className="font-medium text-emerald-600">{formatINR(calc.zakatOwed)}</p>
                </div>
                <div>
                  <p className="text-sm text-gray-500">Total Due</p>
                  <p className="font-medium text-red-600">{formatINR(calc.grandTotalDue)}</p>
                </div>
              </div>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
};

export default ZakatHistory;
