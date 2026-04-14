// Main App component - defines all routes and route protection
import { Routes, Route, Navigate } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import ProtectedRoute from './components/ProtectedRoute'
import Layout from './components/Layout'
import Login from './pages/Login'
import Register from './pages/Register'
import Dashboard from './pages/Dashboard'
import Assets from './pages/Assets'
import AssetForm from './pages/AssetForm'
import ZakatCalculator from './pages/ZakatCalculator'
import ZakatHistory from './pages/ZakatHistory'
import Payments from './pages/Payments'

function App() {
  const { isAuthenticated } = useAuth()

  return (
    <Routes>
      {/* Public routes (redirect if already logged in) */}
      <Route path="/login" element={isAuthenticated ? <Navigate to="/" /> : <Login />} />
      <Route path="/register" element={isAuthenticated ? <Navigate to="/" /> : <Register />} />
      
      {/* Protected routes - require authentication */}
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        {/* Dashboard is the default/home page */}
        <Route index element={<Dashboard />} />
        {/* Asset management routes */}
        <Route path="assets" element={<Assets />} />
        <Route path="assets/new" element={<AssetForm />} />
        <Route path="assets/:id/edit" element={<AssetForm />} />
        {/* Zakat calculation and history */}
        <Route path="zakat/calculate" element={<ZakatCalculator />} />
        <Route path="zakat/history" element={<ZakatHistory />} />
        {/* Payments */}
        <Route path="payments" element={<Payments />} />
      </Route>
      
      {/* Catch-all - redirect to home */}
      <Route path="*" element={<Navigate to="/" />} />
    </Routes>
  )
}

export default App
