// app/register/page.tsx
"use client";

import { useForm } from "react-hook-form";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Info } from "lucide-react";
import { authService } from "@/services/auth.service";
import type { RegisterRequest } from "@/dto/auth.dto";
import { WEB_ROUTES } from "@/constants/routes";

const USER_ROLES = [
  { value: "ROLE_STUDENT", label: "Étudiant" },
  { value: "ROLE_TEACHER", label: "Enseignant" },
  { value: "ROLE_ADMIN", label: "Administrateur" },
  { value: "ROLE_ESTABLISHMENT", label: "Établissement" },
];

export default function RegisterPage() {
  const { register, handleSubmit, watch } = useForm<RegisterRequest>();
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const selectedRole = watch("role");

  const onSubmit = async (data: RegisterRequest) => {
    setIsLoading(true);
    setError(null);
    try {
      await authService.register(data);
      router.push(WEB_ROUTES.LOGIN);
    } catch (err: any) {
      setError("Erreur lors de l'inscription");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="flex items-center justify-center min-h-screen p-4">
      <form
        onSubmit={handleSubmit(onSubmit)}
        className="w-full max-w-md space-y-6 bg-background p-6 rounded-lg border"
      >
        <h1 className="text-2xl font-semibold text-center">Inscription</h1>

        <div className="space-y-2">
          <Label htmlFor="username">Nom d'utilisateur</Label>
          <Input id="username" {...register("username")} required />
        </div>

        <div className="space-y-2">
          <Label htmlFor="password">Mot de passe</Label>
          <Input
            id="password"
            type="password"
            {...register("password")}
            required
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="role">Rôle</Label>
          <select
            id="role"
            {...register("role")}
            className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background file:border-0 file:bg-transparent file:text-sm file:font-medium placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
            required
          >
            <option value="">Sélectionnez un rôle</option>
            {USER_ROLES.map((role) => (
              <option key={role.value} value={role.value}>
                {role.label}
              </option>
            ))}
          </select>
        </div>

        <div className="space-y-4">
          <Alert className="border-blue-200 bg-blue-50">
            <Info className="h-4 w-4 text-blue-600" />
            <AlertDescription className="text-blue-800">
              <strong>Note de démo :</strong> Cette page permet de créer un
              compte avec différents rôles pour tester les fonctionnalités. En
              production, les rôles seraient attribués par un administrateur
              selon les besoins de l'organisation.
            </AlertDescription>
          </Alert>
        </div>

        {error && <p className="text-red-500 text-sm">{error}</p>}

        <Button
          type="submit"
          className="w-full"
          disabled={isLoading || !selectedRole}
        >
          {isLoading ? "Inscription..." : "S'inscrire"}
        </Button>
      </form>
    </div>
  );
}
