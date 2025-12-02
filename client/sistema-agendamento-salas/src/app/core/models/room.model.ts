export interface Room {
  id: number;
  name: string;
  capacity: number;
  building?: string;
  floor?: number;
  status?: 'disponível' | 'ocupada';
  gridRow?: number;
  gridCol?: number;
  resourceIds?: number[];
  averageRating?: number;
  ratingCount?: number;

  // ALTERAÇÃO: Adicionamos 'iconClass' à definição dos recursos.
  resources?: { id: number; name: string; iconClass?: string }[];
}