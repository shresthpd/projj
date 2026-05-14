import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { TerminalAPI } from '../api/endpoints';

export default function PointOfSale() {
  const { id } = useParams();
  const [products, setProducts] = useState<any[]>([]);
  const [cart, setCart] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [orderStatus, setOrderStatus] = useState<string | null>(null);

  useEffect(() => {
    TerminalAPI.getProducts()
      .then(setProducts)
      .finally(() => setLoading(false));
  }, []);

  const addToCart = (product: any) => {
    setCart([...cart, { ...product, quantity: 1 }]);
  };

  const createOrder = async () => {
    if (!id || cart.length === 0) return;
    try {
      const payload = {
        items: cart.map(item => ({ productId: item.id, quantity: item.quantity }))
      };
      const order = await TerminalAPI.createOrder(Number(id), payload);
      setOrderStatus(`Order created successfully! ID: ${order.id}`);
      setCart([]);
    } catch (err) {
      setOrderStatus('Failed to create order.');
    }
  };

  if (loading) return <div>Loading POS...</div>;

  return (
    <div className="flex gap-8">
      <div className="w-2/3">
        <h2 className="text-2xl font-bold mb-4">Products</h2>
        <div className="grid grid-cols-3 gap-4">
          {products.map(product => (
            <div key={product.id} className="border p-4 rounded bg-white shadow-sm cursor-pointer hover:border-blue-500" onClick={() => addToCart(product)}>
              <h3 className="font-semibold">{product.name}</h3>
              <p className="text-gray-600">${product.price}</p>
            </div>
          ))}
        </div>
      </div>
      <div className="w-1/3 bg-white p-6 rounded shadow border">
        <h2 className="text-xl font-bold mb-4">Current Order</h2>
        {cart.map((item, index) => (
          <div key={index} className="flex justify-between mb-2 pb-2 border-b">
            <span>{item.name}</span>
            <span>${item.price}</span>
          </div>
        ))}
        {cart.length > 0 ? (
          <button onClick={createOrder} className="w-full bg-green-600 text-white py-2 rounded mt-4 hover:bg-green-700">
            Submit Order
          </button>
        ) : (
          <p className="text-gray-500 text-center mt-4">Cart is empty</p>
        )}
        {orderStatus && <p className="mt-4 font-semibold text-blue-600">{orderStatus}</p>}
      </div>
    </div>
  );
}