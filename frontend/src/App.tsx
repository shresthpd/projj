import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import Layout from './components/Layout';
import Terminals from './pages/Terminals';
import PointOfSale from './pages/PointOfSale';
import ServiceOrders from './pages/ServiceOrders';

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Layout />}>
          <Route index element={<Navigate to="/terminals" replace />} />
          <Route path="terminals" element={<Terminals />} />
          <Route path="terminals/:id" element={<PointOfSale />} />
          <Route path="orders" element={<ServiceOrders />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;