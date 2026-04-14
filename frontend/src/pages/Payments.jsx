import { useEffect, useState } from 'react';
import api from '../api/axios';
import { Card, Badge } from '../components/ui';

const formatINR = (val) => {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(val || 0);
};

const Payments = () => {
  const [payments, setPayments] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/api/payments').then(res => setPayments(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-600"></div></div>;

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Payments</h1>

      {payments.length === 0 ? (
        <Card>
          <p className="text-gray-500 text-center py-12">No payments recorded yet</p>
        </Card>
      ) : (
        <Card>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-gray-200">
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Date</th>
                  <th className="text-right py-3 px-4 font-medium text-gray-500">Amount</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Method</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Reference</th>
                  <th className="text-left py-3 px-4 font-medium text-gray-500">Notes</th>
                </tr>
              </thead>
              <tbody>
                {payments.map((payment) => (
                  <tr key={payment.id} className="border-b border-gray-100 hover:bg-gray-50">
                    <td className="py-3 px-4">{payment.paymentDate}</td>
                    <td className="py-3 px-4 text-right font-medium text-emerald-600">{formatINR(payment.amountPaid)}</td>
                    <td className="py-3 px-4">
                      {payment.paymentMethod ? <Badge variant="info">{payment.paymentMethod}</Badge> : '-'}
                    </td>
                    <td className="py-3 px-4">{payment.reference || '-'}</td>
                    <td className="py-3 px-4 text-gray-500 max-w-xs truncate">{payment.notes || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}
    </div>
  );
};

export default Payments;
