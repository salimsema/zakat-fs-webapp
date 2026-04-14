import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import api from '../api/axios';
import { Button, Input, Select, Textarea, Card } from '../components/ui';

const AssetForm = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const isEdit = !!id;
  const { register, handleSubmit, formState: { errors }, setValue } = useForm();
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [fetching, setFetching] = useState(true);

  useEffect(() => {
    api.get('/api/categories').then(res => {
      const zakatable = res.data.filter(c => c.zakatable);
      setCategories(zakatable);
    });

    if (isEdit) {
      api.get(`/api/assets/${id}`).then(res => {
        const a = res.data;
        setValue('categoryId', a.categoryId);
        setValue('amount', a.amount);
        setValue('currency', a.currency);
        setValue('valuationDate', a.valuationDate);
        setValue('notes', a.notes || '');
      }).finally(() => setFetching(false));
    } else {
      setFetching(false);
    }
  }, [id, isEdit, setValue]);

  const onSubmit = async (data) => {
    setLoading(true);
    try {
      if (isEdit) {
        await api.put(`/api/assets/${id}`, data);
      } else {
        await api.post('/api/assets', data);
      }
      navigate('/assets');
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to save asset');
    } finally {
      setLoading(false);
    }
  };

  if (fetching) return <div className="flex justify-center py-20"><div className="animate-spin rounded-full h-12 w-12 border-b-2 border-emerald-600"></div></div>;

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">{isEdit ? 'Edit Asset' : 'Add Asset'}</h1>
      <Card>
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
          <Select
            label="Category"
            error={errors.categoryId?.message}
            options={[{ value: '', label: 'Select a category' }, ...categories.map(c => ({ value: c.id, label: c.name }))]}
            {...register('categoryId', { required: 'Category is required', valueAsNumber: true })}
          />
          <Input
            label="Amount"
            type="number"
            step="0.01"
            placeholder="0.00"
            error={errors.amount?.message}
            {...register('amount', { required: 'Amount is required', valueAsNumber: true, min: { value: 0.01, message: 'Must be greater than 0' } })}
          />
          <Input
            label="Currency"
            type="text"
            placeholder="CAD, INR, USD, etc."
            error={errors.currency?.message}
            {...register('currency', { required: 'Currency is required', pattern: { value: /^[A-Z]{3}$/, message: 'Must be a 3-letter code (e.g., CAD)' } })}
          />
          <Input
            label="Valuation Date"
            type="date"
            error={errors.valuationDate?.message}
            {...register('valuationDate', { required: 'Date is required' })}
          />
          <Textarea
            label="Notes (optional)"
            placeholder="Any additional details..."
            {...register('notes')}
          />
          <div className="flex gap-3">
            <Button type="submit" disabled={loading}>
              {loading ? 'Saving...' : isEdit ? 'Update Asset' : 'Add Asset'}
            </Button>
            <Button type="button" variant="secondary" onClick={() => navigate('/assets')}>
              Cancel
            </Button>
          </div>
        </form>
      </Card>
    </div>
  );
};

export default AssetForm;
