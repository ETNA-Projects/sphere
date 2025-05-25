import { z } from "zod";
import { addressSchema } from "./address.model";

export const userFormSchema = z.object({
  username: z.string().min(3).max(50),
  addresses: z.array(addressSchema),
});

export type UserFormValues = z.infer<typeof userFormSchema>;
