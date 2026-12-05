/**
 * Our own product model. Every data source (Fake Store today, a database or
 * PIM tomorrow) must map into this shape, so clients never see upstream formats.
 */
export interface Product {
  id: number;
  title: string;
  description: string;
  /** Price in USD (Fake Store has no currency field; see DECISIONS.md). */
  price: number;
  category: string;
  imageUrl: string;
  rating: {
    rate: number;
    count: number;
  };
}

export interface CategoryProducts {
  category: string;
  topRated: Product[];
  others: Product[];
}
