import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/axios';
import { Card, Badge } from '../components/ui';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';

const COLORS = ['#059669', '#0891b2', '#6366f1', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899'];

const formatCurrency = (val) => {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(val);
};

const Dashboard = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/api/dashboard').then(res => setData(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-600"></div></div>;

  const chartData = Object.entries(data?.wealthByCategory || {}).map(([name, value]) => ({ name, value: parseFloat(value) }));

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <Link to="/zakat/calculate" className="px-4 py-2 bg-emerald-600 text-white rounded-lg hover:bg-emerald-700 transition-colors font-medium">
          Calculate Zakat
        </Link>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        <Card>
          <p className="text-sm text-gray-500">Total Wealth</p>
          <p className="text-2xl font-bold text-gray-900 mt-1">{formatCurrency(data?.totalZakatableWealth)}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Nisab Threshold</p>
          <p className="text-2xl font-bold text-gray-900 mt-1">{formatCurrency(data?.nisabThreshold)}</p>
          <Badge variant={data?.aboveNisab ? 'success' : 'warning'} className="mt-2">
            {data?.aboveNisab ? 'Above Nisab' : 'Below Nisab'}
          </Badge>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Zakat Owed</p>
          <p className="text-2xl font-bold text-emerald-600 mt-1">{formatCurrency(data?.currentZakatOwed)}</p>
        </Card>
        <Card>
          <p className="text-sm text-gray-500">Total Paid</p>
          <p className="text-2xl font-bold text-gray-900 mt-1">{formatCurrency(data?.totalPaidAllTime)}</p>
          {data?.totalPendingAllTime > 0 && (
            <Badge variant="danger" className="mt-2">Pending: {formatCurrency(data?.totalPendingAllTime)}</Badge>
          )}
        </Card>
      </div>

      {chartData.length > 0 && (
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <Card>
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Wealth by Category</h3>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="name" />
                <YAxis />
                <Tooltip formatter={(value) => formatCurrency(value)} />
                <Bar dataKey="value" fill="#059669" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </Card>
          <Card>
            <h3 className="text-lg font-semibold text-gray-900 mb-4">Distribution</h3>
            <ResponsiveContainer width="100%" height={300}>
              <PieChart>
                <Pie data={chartData} cx="50%" cy="50%" outerRadius={100} dataKey="value" label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}>
                  {chartData.map((_, index) => (
                    <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                  ))}
                </Pie>
                <Tooltip formatter={(value) => formatCurrency(value)} />
              </PieChart>
            </ResponsiveContainer>
          </Card>
        </div>
      )}

      <Card>
        <h3 className="text-lg font-semibold text-gray-900 mb-4">Recent Payments</h3>
        {data?.recentPayments?.length > 0 ? (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Date</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Amount</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Method</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Reference</th>
                </tr>
              </thead>
              <tbody>
                {data.recentPayments.map((p) => (
                  <tr key={p.id} className="border-b border-gray-100">
                    <td className="py-3 px-4">{p.paymentDate}</td>
                    <td className="py-3 px-4 font-medium">{formatCurrency(p.amountPaid)}</td>
                    <td className="py-3 px-4">{p.paymentMethod || '-'}</td>
                    <td className="py-3 px-4">{p.reference || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        ) : (
          <p className="text-gray-500 text-center py-8">No payments recorded yet</p>
        )}
      </Card>
    </div>
  );
};

export default Dashboard;
