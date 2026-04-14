// Header component - shows user info and logout button
// Appears at the top of the main content area (sidebar layout)
import { useAuth } from '../context/AuthContext';

const Header = () => {
  const { user, logout } = useAuth(); // Get user data and logout function from auth context

  return (
    <header className="bg-white shadow-sm border-b border-gray-200 px-6 py-4 flex items-center justify-between">
      {/* User greeting */}
      <div>
        <h2 className="text-lg font-semibold text-gray-800">Welcome, {user?.fullName}</h2>
      </div>
      {/* Logout button */}
      <button
        onClick={logout}
        className="px-4 py-2 text-sm font-medium text-gray-700 bg-gray-100 rounded-lg hover:bg-gray-200 transition-colors"
      >
        Logout
      </button>
    </header>
  );
};

export default Header;
