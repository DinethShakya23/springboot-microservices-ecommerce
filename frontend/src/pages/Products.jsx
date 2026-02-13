import { useState, useEffect } from "react";
import { ShoppingCart, Package as PackageIcon } from "lucide-react";
import { catalogApi } from "../api";
import { useAuth } from "../context/AuthContext";
import { useCart } from "../context/CartContext";
import { formatPrice } from "../components/Shared";
import toast from "react-hot-toast";
import { useNavigate } from "react-router-dom";

export default function Products() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const { isAuthenticated } = useAuth();
  const { addItem } = useCart();
  const navigate = useNavigate();
  const [addingId, setAddingId] = useState(null);

  useEffect(() => {
    const fetch = async () => {
      try {
        const res = await catalogApi.getProducts();
        setProducts(res.data.data || []);
      } catch {
        toast.error("Failed to load products");
      } finally {
        setLoading(false);
      }
    };
    fetch();
  }, []);

  const handleAddToCart = async (product) => {
    if (!isAuthenticated) {
      navigate("/login");
      return;
    }
    setAddingId(product.id);
    try {
      await addItem(product.id, 1);
      toast.success(`${product.name} added to cart`);
    } catch (err) {
      toast.error(err.response?.data?.message || "Failed to add to cart");
    } finally {
      setAddingId(null);
    }
  };

  const filtered = products.filter(
    (p) =>
      p.name?.toLowerCase().includes(search.toLowerCase()) ||
      p.description?.toLowerCase().includes(search.toLowerCase()),
  );

  if (loading) return <div className="spinner" />;

  return (
    <div>
      <div className="page-header">
        <h1>Fresh Groceries</h1>
        <input
          className="form-input"
          style={{ maxWidth: 300 }}
          placeholder="Search products..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {filtered.length === 0 ? (
        <div className="empty-state">
          <PackageIcon size={48} />
          <h3>No products found</h3>
          <p>
            {search
              ? "Try a different search term"
              : "Products will appear here soon"}
          </p>
        </div>
      ) : (
        <div className="grid grid-3">
          {filtered.map((product) => (
            <div key={product.id} className="product-card">
              <div className="product-img">
                {product.imageUrl ? (
                  <img
                    src={product.imageUrl}
                    alt={product.name}
                    style={{
                      width: "100%",
                      height: "100%",
                      objectFit: "cover",
                    }}
                  />
                ) : (
                  <PackageIcon size={48} />
                )}
              </div>
              <div className="product-info">
                <h3>{product.name}</h3>
                <div className="price">{formatPrice(product.price)}</div>
                <p className="desc">
                  {product.description || "Fresh quality product"}
                </p>
                <button
                  className="btn btn-primary btn-block"
                  onClick={() => handleAddToCart(product)}
                  disabled={addingId === product.id}
                >
                  <ShoppingCart size={16} />
                  {addingId === product.id ? "Adding..." : "Add to Cart"}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
