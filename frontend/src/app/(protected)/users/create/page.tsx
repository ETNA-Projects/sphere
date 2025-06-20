"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { userService } from "@/services/user.service";
import { establishmentService } from "@/services/establishment.service";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Alert, AlertDescription } from "@/components/ui/alert";
import { toast } from "sonner";
import {
  UserPlus,
  Save,
  ArrowLeft,
  Loader2,
  Eye,
  EyeOff,
  Users,
  Building,
  KeyRound,
  Shield,
  Info,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import { useAuth } from "@/hooks/useAuth";
import { isAdmin } from "@/lib/roles";
import type { CreateUserRequest, UserRole } from "@/dto/user.dto";
import type { EstablishmentDto } from "@/dto/establishment.dto";

// Schéma de validation
const createUserSchema = z
  .object({
    username: z
      .string()
      .min(3, "Le nom d'utilisateur doit contenir au moins 3 caractères")
      .max(50, "Le nom d'utilisateur ne peut pas dépasser 50 caractères")
      .regex(
        /^[a-zA-Z0-9_-]+$/,
        "Le nom d'utilisateur ne peut contenir que des lettres, chiffres, tirets et underscores"
      ),
    password: z
      .string()
      .min(8, "Le mot de passe doit contenir au moins 8 caractères")
      .regex(
        /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/,
        "Le mot de passe doit contenir au moins une minuscule, une majuscule et un chiffre"
      ),
    confirmPassword: z.string(),
    role: z.string().min(1, "Veuillez sélectionner un rôle"),
    establishmentId: z
      .string()
      .min(1, "Veuillez sélectionner un établissement"),
  })
  .refine((data) => data.password === data.confirmPassword, {
    message: "Les mots de passe ne correspondent pas",
    path: ["confirmPassword"],
  });

type UserCreateFormData = z.infer<typeof createUserSchema>;

const USER_ROLES = [
  {
    value: "ROLE_STUDENT",
    label: "Étudiant",
    description: "Accès aux cours et exercices",
    icon: Users,
    color: "text-blue-600 bg-blue-50",
  },
  {
    value: "ROLE_TEACHER",
    label: "Enseignant",
    description: "Création de cours et gestion des classes",
    icon: Shield,
    color: "text-green-600 bg-green-50",
  },
  {
    value: "ROLE_ADMIN",
    label: "Administrateur",
    description: "Accès complet au système",
    icon: KeyRound,
    color: "text-purple-600 bg-purple-50",
  },
  {
    value: "ROLE_ESTABLISHMENT",
    label: "Gestionnaire d'établissement",
    description: "Gestion de l'établissement",
    icon: Building,
    color: "text-orange-600 bg-orange-50",
  },
];

export default function CreateUserPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
    control,
    watch,
  } = useForm<UserCreateFormData>({
    resolver: zodResolver(createUserSchema),
  });

  const selectedRole = watch("role");

  // Vérifier les permissions
  useEffect(() => {
    if (user && !isAdmin(user)) {
      router.push(WEB_ROUTES.HOME);
      toast.error("Accès refusé", {
        description:
          "Vous n'avez pas les permissions pour créer des utilisateurs.",
      });
    }
  }, [user, router]);

  // Charger les établissements
  useEffect(() => {
    const loadEstablishments = async () => {
      try {
        setIsLoading(true);
        const establishmentsData = await establishmentService.getAll();
        setEstablishments(establishmentsData);
      } catch (error) {
        console.error("Erreur chargement établissements:", error);
        toast.error("Erreur", {
          description: "Impossible de charger les établissements.",
        });
      } finally {
        setIsLoading(false);
      }
    };
    loadEstablishments();
  }, []);

  const handleSave = async (data: UserCreateFormData) => {
    setIsSaving(true);
    try {
      const requestData: CreateUserRequest = {
        username: data.username.toLowerCase(),
        password: data.password,
        role: data.role as UserRole,
        establishmentId: Number(data.establishmentId),
      };

      const newUser = await userService.create(requestData);

      toast.success("Utilisateur créé avec succès !", {
        description: `L'utilisateur ${
          newUser.username
        } a été ajouté avec le rôle ${
          USER_ROLES.find((r) => r.value === newUser.role)?.label
        }.`,
      });

      router.push(WEB_ROUTES.USERS);
    } catch (error: any) {
      toast.error("Erreur lors de la création", {
        description: error.message || "Une erreur est survenue.",
      });
    } finally {
      setIsSaving(false);
    }
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <Loader2 className="h-8 w-8 animate-spin" />
      </div>
    );
  }

  const selectedRoleInfo = USER_ROLES.find((r) => r.value === selectedRole);

  return (
    <div className="min-h-screen bg-gradient-to-br from-slate-50 via-blue-50 to-indigo-50 py-8 flex items-center justify-center">
      <div className="container mx-auto px-4 max-w-2xl">
        <Link
          href={WEB_ROUTES.USERS}
          className="inline-flex items-center gap-2 text-muted-foreground hover:text-foreground transition-colors mb-6 group"
        >
          <ArrowLeft className="h-4 w-4 group-hover:-translate-x-1 transition-transform" />
          Retour à la liste des utilisateurs
        </Link>

        <form onSubmit={handleSubmit(handleSave)}>
          <Card className="shadow-2xl shadow-blue-500/10 border-0 bg-white/80 backdrop-blur-sm">
            <CardHeader className="text-center pb-8">
              <div className="mx-auto w-16 h-16 bg-gradient-to-br from-blue-500 to-indigo-600 rounded-full flex items-center justify-center mb-4">
                <UserPlus className="h-8 w-8 text-white" />
              </div>
              <CardTitle className="text-3xl font-bold bg-gradient-to-r from-blue-600 to-indigo-600 bg-clip-text text-transparent">
                Créer un utilisateur
              </CardTitle>
              <CardDescription className="text-lg text-muted-foreground">
                Ajoutez un nouvel utilisateur au système avec ses informations
                et permissions
              </CardDescription>
            </CardHeader>

            <CardContent className="space-y-8 pt-0">
              <Alert className="border-blue-200 bg-blue-50/50 backdrop-blur-sm">
                <Info className="h-4 w-4 text-blue-600" />
                <AlertDescription className="text-blue-800">
                  L'utilisateur sera automatiquement assigné à l'établissement
                  sélectionné et recevra les permissions correspondant à son
                  rôle.
                </AlertDescription>
              </Alert>

              {/* Informations de base */}
              <div className="space-y-6">
                <div>
                  <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                    <Users className="h-5 w-5 text-blue-600" />
                    Informations personnelles
                  </h3>

                  <div className="space-y-4">
                    <div className="space-y-2">
                      <Label htmlFor="username" className="text-sm font-medium">
                        Nom d'utilisateur *
                      </Label>
                      <Input
                        id="username"
                        placeholder="Ex: john.doe, marie_martin..."
                        {...register("username")}
                        className={`transition-all duration-200 ${
                          errors.username
                            ? "border-red-300 focus:border-red-500 focus:ring-red-200"
                            : "border-gray-200 focus:border-blue-500 focus:ring-blue-200"
                        }`}
                      />
                      {errors.username && (
                        <p className="text-sm text-red-600 flex items-center gap-1">
                          <span className="w-1 h-1 bg-red-600 rounded-full"></span>
                          {errors.username.message}
                        </p>
                      )}
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                      <div className="space-y-2">
                        <Label
                          htmlFor="password"
                          className="text-sm font-medium"
                        >
                          Mot de passe *
                        </Label>
                        <div className="relative">
                          <Input
                            id="password"
                            type={showPassword ? "text" : "password"}
                            placeholder="••••••••"
                            {...register("password")}
                            className={`pr-10 transition-all duration-200 ${
                              errors.password
                                ? "border-red-300 focus:border-red-500 focus:ring-red-200"
                                : "border-gray-200 focus:border-blue-500 focus:ring-blue-200"
                            }`}
                          />
                          <button
                            type="button"
                            onClick={() => setShowPassword(!showPassword)}
                            className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-700 transition-colors"
                          >
                            {showPassword ? (
                              <EyeOff className="h-4 w-4" />
                            ) : (
                              <Eye className="h-4 w-4" />
                            )}
                          </button>
                        </div>
                        {errors.password && (
                          <p className="text-sm text-red-600 flex items-center gap-1">
                            <span className="w-1 h-1 bg-red-600 rounded-full"></span>
                            {errors.password.message}
                          </p>
                        )}
                      </div>

                      <div className="space-y-2">
                        <Label
                          htmlFor="confirmPassword"
                          className="text-sm font-medium"
                        >
                          Confirmer le mot de passe *
                        </Label>
                        <div className="relative">
                          <Input
                            id="confirmPassword"
                            type={showConfirmPassword ? "text" : "password"}
                            placeholder="••••••••"
                            {...register("confirmPassword")}
                            className={`pr-10 transition-all duration-200 ${
                              errors.confirmPassword
                                ? "border-red-300 focus:border-red-500 focus:ring-red-200"
                                : "border-gray-200 focus:border-blue-500 focus:ring-blue-200"
                            }`}
                          />
                          <button
                            type="button"
                            onClick={() =>
                              setShowConfirmPassword(!showConfirmPassword)
                            }
                            className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-500 hover:text-gray-700 transition-colors"
                          >
                            {showConfirmPassword ? (
                              <EyeOff className="h-4 w-4" />
                            ) : (
                              <Eye className="h-4 w-4" />
                            )}
                          </button>
                        </div>
                        {errors.confirmPassword && (
                          <p className="text-sm text-red-600 flex items-center gap-1">
                            <span className="w-1 h-1 bg-red-600 rounded-full"></span>
                            {errors.confirmPassword.message}
                          </p>
                        )}
                      </div>
                    </div>
                  </div>
                </div>

                {/* Rôle et permissions */}
                <div>
                  <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                    <Shield className="h-5 w-5 text-blue-600" />
                    Rôle et permissions
                  </h3>

                  <div className="space-y-4">
                    <div className="space-y-2">
                      <Label htmlFor="role" className="text-sm font-medium">
                        Rôle *
                      </Label>
                      <Controller
                        name="role"
                        control={control}
                        render={({ field }) => (
                          <Select
                            value={field.value}
                            onValueChange={field.onChange}
                          >
                            <SelectTrigger
                              className={`transition-all duration-200 ${
                                errors.role
                                  ? "border-red-300 focus:border-red-500 focus:ring-red-200"
                                  : "border-gray-200 focus:border-blue-500 focus:ring-blue-200"
                              }`}
                            >
                              <SelectValue>
                                {selectedRoleInfo ? (
                                  <div className="flex items-center gap-2">
                                    <div
                                      className={`p-1 rounded ${selectedRoleInfo.color}`}
                                    >
                                      <selectedRoleInfo.icon className="h-3 w-3" />
                                    </div>
                                    {selectedRoleInfo.label}
                                  </div>
                                ) : (
                                  "Sélectionnez un rôle"
                                )}
                              </SelectValue>
                            </SelectTrigger>
                            <SelectContent>
                              {USER_ROLES.map((role) => (
                                <SelectItem key={role.value} value={role.value}>
                                  <div className="flex items-center gap-3 py-1">
                                    <div
                                      className={`p-1.5 rounded ${role.color}`}
                                    >
                                      <role.icon className="h-3 w-3" />
                                    </div>
                                    <div>
                                      <div className="font-medium">
                                        {role.label}
                                      </div>
                                      <div className="text-xs text-muted-foreground">
                                        {role.description}
                                      </div>
                                    </div>
                                  </div>
                                </SelectItem>
                              ))}
                            </SelectContent>
                          </Select>
                        )}
                      />
                      {errors.role && (
                        <p className="text-sm text-red-600 flex items-center gap-1">
                          <span className="w-1 h-1 bg-red-600 rounded-full"></span>
                          {errors.role.message}
                        </p>
                      )}
                    </div>

                    {selectedRoleInfo && (
                      <div
                        className={`p-4 rounded-lg border ${selectedRoleInfo.color} border-current/20`}
                      >
                        <div className="flex items-center gap-2 mb-2">
                          <selectedRoleInfo.icon className="h-4 w-4" />
                          <span className="font-medium text-sm">
                            Permissions du rôle {selectedRoleInfo.label}
                          </span>
                        </div>
                        <p className="text-sm opacity-80">
                          {selectedRoleInfo.description}
                        </p>
                      </div>
                    )}
                  </div>
                </div>

                {/* Établissement */}
                <div>
                  <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                    <Building className="h-5 w-5 text-blue-600" />
                    Affectation
                  </h3>

                  <div className="space-y-2">
                    <Label
                      htmlFor="establishmentId"
                      className="text-sm font-medium"
                    >
                      Établissement *
                    </Label>
                    <Controller
                      name="establishmentId"
                      control={control}
                      render={({ field }) => (
                        <Select
                          value={field.value}
                          onValueChange={field.onChange}
                        >
                          <SelectTrigger
                            className={`transition-all duration-200 ${
                              errors.establishmentId
                                ? "border-red-300 focus:border-red-500 focus:ring-red-200"
                                : "border-gray-200 focus:border-blue-500 focus:ring-blue-200"
                            }`}
                          >
                            <SelectValue>
                              {establishments.find(
                                (e) => e.id.toString() === field.value
                              )?.name || "Sélectionnez un établissement"}
                            </SelectValue>
                          </SelectTrigger>
                          <SelectContent>
                            {establishments.map((establishment) => (
                              <SelectItem
                                key={establishment.id}
                                value={establishment.id.toString()}
                              >
                                <div className="flex items-center gap-2">
                                  <Building className="h-4 w-4 text-gray-500" />
                                  {establishment.name}
                                  <span className="text-xs text-muted-foreground ml-2">
                                    ({establishment.type})
                                  </span>
                                </div>
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      )}
                    />
                    {errors.establishmentId && (
                      <p className="text-sm text-red-600 flex items-center gap-1">
                        <span className="w-1 h-1 bg-red-600 rounded-full"></span>
                        {errors.establishmentId.message}
                      </p>
                    )}
                  </div>
                </div>
              </div>

              <div className="flex justify-end pt-6 border-t border-gray-100">
                <Button
                  type="submit"
                  disabled={isSaving}
                  className="bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white px-8 py-2.5 rounded-lg font-medium transition-all duration-200 shadow-lg hover:shadow-xl disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {isSaving ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin mr-2" />
                      Création en cours...
                    </>
                  ) : (
                    <>
                      <Save className="h-4 w-4 mr-2" />
                      Créer l'utilisateur
                    </>
                  )}
                </Button>
              </div>
            </CardContent>
          </Card>
        </form>
      </div>
    </div>
  );
}
