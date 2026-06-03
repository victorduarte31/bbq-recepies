export type CookingMethod = 'smoked' | 'grilled' | 'pit' | 'reverse-sear';
export type Difficulty = 'easy' | 'medium' | 'hard';

export interface Recipe {
  id: string;
  title: string;
  description: string;
  cut: string;
  method: CookingMethod;
  difficulty: Difficulty;
  prepTimeMin: number;
  cookTimeMin: number;
  servings: number;
  ingredients: string[];
  steps: string[];
  imageUrl?: string;
  tags: string[];
  authorId: string;
  createdAt: string;
  likes: number;
  likedBy: string[];
}

export interface RecipeInput {
  title: string;
  description: string;
  cut: string;
  method: CookingMethod;
  difficulty: Difficulty;
  prepTimeMin: number;
  cookTimeMin: number;
  servings: number;
  ingredients: string[];
  steps: string[];
  imageUrl?: string;
  tags: string[];
}
