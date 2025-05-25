import { z } from "zod";

export const addressSchema = z.object({
  id: z.number().optional(),
  street: z.string().min(1),
  postalCode: z.string().min(1),
  city: z.string().min(1),
  country: z.string().min(1),
});
