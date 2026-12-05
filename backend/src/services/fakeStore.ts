import axios from "axios";

const FAKE_STORE_BASE_URL = "https://fakestoreapi.com";

export interface FakeStoreProduct {
  id: number;
  title: string;
  price: number;
  description: string;
  category: string;
  image: string;
  rating: {
    rate: number;
    count: number;
  };
}

export const fetchAllProducts = async (): Promise<FakeStoreProduct[]> => {
  const response = await axios.get(`${FAKE_STORE_BASE_URL}/products`);
  return response.data;
};

export const fetchProductById = async (id: number): Promise<FakeStoreProduct | null> => {
  try {
    const response = await axios.get(`${FAKE_STORE_BASE_URL}/products/${id}`);
    return response.data;
  } catch (error) {
    return null;
  }
};

export const fetchAllCategories = async (): Promise<string[]> => {
  const response = await axios.get(`${FAKE_STORE_BASE_URL}/products/categories`);
  return response.data;
};

export const fetchProductsByCategory = async (category: string): Promise<FakeStoreProduct[]> => {
  const response = await axios.get(`${FAKE_STORE_BASE_URL}/products/category/${category}`);
  return response.data;
};
