// app/register/page.tsx
"use client";

import { useForm } from "react-hook-form";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Switch } from "@/components/ui/switch";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { Info } from "lucide-react";
import { authService } from "@/services/auth.service";
import type { RegisterRequest } from "@/dto/auth.dto";
import { WEB_ROUTES } from "@/constants/routes";

export default function RegisterPage() {
  const { register, handleSubmit } = useForm<RegisterRequest>();
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isAdmin, setIsAdmin] = useState(false);

  const onSubmit = async (data: RegisterRequest) => {
    setIsLoading(true);
    setError(null);
    try {
      await authService.register({ ...data, isAdmin });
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

        <div className="space-y-4">
          <div className="flex items-center space-x-2">
            <Switch
              id="admin-toggle"
              checked={isAdmin}
              onCheckedChange={setIsAdmin}
            />
            <Label htmlFor="admin-toggle" className="font-medium">
              Créer un compte administrateur
            </Label>
          </div>

          <Alert className="border-blue-200 bg-blue-50">
            <Info className="h-4 w-4 text-blue-600" />
            <AlertDescription className="text-blue-800">
              <strong>Note de démo :</strong> Cette option permet de créer
              facilement un compte administrateur pour tester les
              fonctionnalités. En production, les droits admin seraient
              attribués par un administrateur existant.
            </AlertDescription>
          </Alert>
        </div>

        {error && <p className="text-red-500 text-sm">{error}</p>}

        <Button type="submit" className="w-full" disabled={isLoading}>
          {isLoading ? "Inscription..." : "S'inscrire"}
        </Button>
      </form>
    </div>
  );
}
