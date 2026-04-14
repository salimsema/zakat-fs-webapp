import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import api from '../api/axios';
import { Button, Input, Card, Badge, Modal } from '../components/ui';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

const formatINR = (val) => {
  return new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 2 }).format(val || 0);
};

const ZakatCalculator = () => {
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors } } = useForm();
  const [assets, setAssets] = useState([]);
  const [categories, setCategories] = useState([]);
  const [currencies, setCurrencies] = useState([]);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [fetching, setFetching] = useState(true);
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [paymentForm, setPaymentForm] = useState({ amountPaid: '', paymentDate: '', paymentMethod: '', reference: '', notes: '' });

  useEffect(() => {
    Promise.all([
      api.get('/api/assets'),
      api.get('/api/categories'),
    ]).then(([assetsRes, catRes]) => {
      setAssets(assetsRes.data);
      setCategories(catRes.data);
      const uniqueCurrencies = [...new Set(assetsRes.data.map(a => a.currency))];
      setCurrencies(uniqueCurrencies);
    }).finally(() => setFetching(false));
  }, []);

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      const exchangeRates = {};
      currencies.forEach(cur => {
        exchangeRates[cur] = parseFloat(data[`rate_${cur}`] || 1);
      });

      const payload = {
        goldPricePerGram: parseFloat(data.goldPricePerGram),
        exchangeRates,
        advancePaymentOnNewWealth: data.advancePayment || false,
      };

      const res = await api.post('/api/zakat/calculate', payload);
      setResult(res.data);
    } catch (err) {
      alert(err.response?.data?.message || 'Calculation failed');
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentSubmit = async () => {
    try {
      await api.post('/api/payments', {
        ...paymentForm,
        amountPaid: parseFloat(paymentForm.amountPaid),
        calculationId: result?.id,
      });
      setShowPaymentModal(false);
      alert('Payment recorded successfully!');
      navigate('/');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to record payment');
    }
  };

  if (fetching) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-600"></div></div>;

  const categoryTotals = {};
  assets.forEach(asset => {
    const name = asset.categoryName;
    if (!categoryTotals[name]) categoryTotals[name] = 0;
    categoryTotals[name] += parseFloat(asset.amount);
  });

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Calculate Zakat</h1>

      {!result && (
        <Card>
          <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Current Assets Summary</h3>
              {Object.keys(categoryTotals).length > 0 ? (
                <div className="space-y-2">
                  {Object.entries(categoryTotals).map(([name, total]) => (
                    <div key={name} className="flex justify-between py-2 border-b border-gray-100">
                      <span className="text-gray-700">{name}</span>
                      <span className="font-medium">{total.toLocaleString()}</span>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-gray-500">No assets added yet. Add assets first.</p>
              )}
            </div>

            <div>
              <h3 className="text-lg font-semibold text-gray-900 mb-4">Rates for Calculation</h3>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <Input
                  label="Gold Price per Gram (INR)"
                  type="number"
                  step="0.01"
                  placeholder="e.g., 6500"
                  error={errors.goldPricePerGram?.message}
                  {...register('goldPricePerGram', { required: 'Gold price is required', valueAsNumber: true })}
                />
                {currencies.map(cur => (
                  <Input
                    key={cur}
                    label={`Exchange Rate: 1 ${cur} = ? INR`}
                    type="number"
                    step="0.01"
                    placeholder={cur === 'INR' ? '1' : 'e.g., 62.50'}
                    defaultValue={cur === 'INR' ? 1 : ''}
                    {...register(`rate_${cur}`, { valueAsNumber: true })}
                  />
                ))}
              </div>
            </div>

            <div className="flex items-center gap-3">
              <input type="checkbox" id="advance" className="w-4 h-4 text-emerald-600" {...register('advancePayment')} />
              <label htmlFor="advance" className="text-sm text-gray-700">
                Pay Zakat on new wealth too (advance payment)
              </label>
            </div>

            <Button type="submit" disabled={loading || assets.length === 0}>
              {loading ? 'Calculating...' : 'Calculate Zakat'}
            </Button>
          </form>
        </Card>
      )}

      {result && (
        <div className="space-y-6">
          <Card>
            <div className="flex items-center justify-between mb-6">
              <h3 className="text-lg font-semibold text-gray-900">
                Zakat Summary — Hijri {result.hijriYear}
              </h3>
              <Badge variant={result.status === 'SETUP' ? 'info' : result.status === 'PAID' ? 'success' : 'warning'}>
                {result.status}
              </Badge>
            </div>

            {result.status === 'SETUP' ? (
              <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
                <p className="text-blue-800 font-medium">First Year — Benchmark Established</p>
                <p className="text-blue-600 text-sm mt-1">No Zakat is due this year. Your wealth has been recorded as the benchmark for next year&apos;s calculation.</p>
              </div>
            ) : (
              <>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-6">
                  <div className="bg-gray-50 rounded-lg p-4">
                    <p className="text-sm text-gray-500">Zakatable Wealth</p>
                    <p className="text-xl font-bold text-gray-900">{formatINR(result.totalZakatableWealth)}</p>
                  </div>
                  <div className="bg-gray-50 rounded-lg p-4">
                    <p className="text-sm text-gray-500">Nisab Threshold</p>
                    <p className="text-xl font-bold text-gray-900">{formatINR(result.nisabThreshold)}</p>
                  </div>
                  <div className="bg-gray-50 rounded-lg p-4">
                    <p className="text-sm text-gray-500">Zakat Owed (2.5%)</p>
                    <p className="text-xl font-bold text-emerald-600">{formatINR(result.zakatOwed)}</p>
                  </div>
                  <div className="bg-gray-50 rounded-lg p-4">
                    <p className="text-sm text-gray-500">Grand Total Due</p>
                    <p className="text-xl font-bold text-red-600">{formatINR(result.grandTotalDue)}</p>
                  </div>
                </div>

                {result.previousPending > 0 && (
                  <div className="mb-4 p-3 bg-yellow-50 border border-yellow-200 rounded-lg">
                    <p className="text-yellow-800 text-sm">Previous pending: {formatINR(result.previousPending)}</p>
                  </div>
                )}

                {result.categoryBreakdown && Object.keys(result.categoryBreakdown).length > 0 && (
                  <div className="mb-6">
                    <h4 className="font-medium text-gray-900 mb-3">Category Breakdown</h4>
                    <ResponsiveContainer width="100%" height={250}>
                      <BarChart data={Object.entries(result.categoryBreakdown).map(([name, value]) => ({ name, zakatable: parseFloat(value) }))}>
                        <CartesianGrid strokeDasharray="3 3" />
                        <XAxis dataKey="name" />
                        <YAxis />
                        <Tooltip formatter={(value) => formatINR(value)} />
                        <Bar dataKey="zakatable" fill="#059669" radius={[4, 4, 0, 0]} />
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                )}

                <div className="flex gap-3">
                  <Button onClick={() => {
                    setPaymentForm({
                      amountPaid: result.grandTotalDue,
                      paymentDate: new Date().toISOString().split('T')[0],
                      paymentMethod: '',
                      reference: '',
                      notes: '',
                    });
                    setShowPaymentModal(true);
                  }}>
                    Record Payment
                  </Button>
                  <Button variant="secondary" onClick={() => { setResult(null); }}>
                    Recalculate
                  </Button>
                </div>
              </>
            )}
          </Card>
        </div>
      )}

      <Modal isOpen={showPaymentModal} onClose={() => setShowPaymentModal(false)} title="Record Payment">
        <div className="space-y-4">
          <Input
            label="Amount Paid (INR)"
            type="number"
            step="0.01"
            value={paymentForm.amountPaid}
            onChange={(e) => setPaymentForm({ ...paymentForm, amountPaid: e.target.value })}
          />
          <Input
            label="Payment Date"
            type="date"
            value={paymentForm.paymentDate}
            onChange={(e) => setPaymentForm({ ...paymentForm, paymentDate: e.target.value })}
          />
          <Input
            label="Payment Method"
            type="text"
            placeholder="e.g., Bank Transfer, Cash"
            value={paymentForm.paymentMethod}
            onChange={(e) => setPaymentForm({ ...paymentForm, paymentMethod: e.target.value })}
          />
          <Input
            label="Reference"
            type="text"
            placeholder="e.g., Islamic Relief Canada"
            value={paymentForm.reference}
            onChange={(e) => setPaymentForm({ ...paymentForm, reference: e.target.value })}
          />
          <Input
            label="Notes"
            type="text"
            placeholder="Optional notes"
            value={paymentForm.notes}
            onChange={(e) => setPaymentForm({ ...paymentForm, notes: e.target.value })}
          />
          <div className="flex gap-3">
            <Button onClick={handlePaymentSubmit}>Submit Payment</Button>
            <Button variant="secondary" onClick={() => setShowPaymentModal(false)}>Cancel</Button>
          </div>
        </div>
      </Modal>
    </div>
  );
};

export default ZakatCalculator;
