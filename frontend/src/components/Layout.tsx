import { Link, Outlet } from 'react-router-dom';

export default function Layout() {
  return (
    <div className="min-h-screen bg-gray-50 flex flex-col">
      <nav className="bg-blue-600 text-white shadow-md">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex justify-between h-16">
            <div className="flex">
              <div className="flex-shrink-0 flex items-center font-bold text-xl">
                TekPay Platform
              </div>
              <div className="ml-6 flex items-center space-x-4">
                <Link to="/terminals" className="hover:bg-blue-500 px-3 py-2 rounded-md">Terminals</Link>
                <Link to="/orders" className="hover:bg-blue-500 px-3 py-2 rounded-md">Service Orders</Link>
                <Link to="/notifications" className="hover:bg-blue-500 px-3 py-2 rounded-md">Notifications</Link>
              </div>
            </div>
          </div>
        </div>
      </nav>
      <main className="flex-grow max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 w-full">
        <Outlet />
      </main>
    </div>
  );
}