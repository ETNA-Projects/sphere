"use client";

import { useState, useEffect } from "react";
import { useRouter } from "next/navigation";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { classroomService } from "@/services/classroom.service";
import { establishmentService } from "@/services/establishment.service";
import { userService } from "@/services/user.service";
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
import { toast } from "sonner";
import {
  BookOpen,
  Save,
  ArrowLeft,
  Loader2,
  Building,
  GraduationCap,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import { useAuth } from "@/hooks/useAuth";
import { isTeacher } from "@/lib/roles";
import type { CreateClassroomRequest } from "@/dto/classroom.dto";
import type { EstablishmentDto } from "@/dto/establishment.dto";
import type { UserDto } from "@/dto/user.dto";
import type { UserFullDto } from "@/dto/userFull.dto";

// Schéma de validation - conditionnel selon le rôle
const createClassroomSchema = (isTeacherUser: boolean) =>
  z.object({
    className: z
      .string()
      .min(3, "Le nom de la classe doit contenir au moins 3 caractères"),
    establishmentId: isTeacherUser
      ? z.string().optional()
      : z.string().min(1, "Veuillez sélectionner un établissement"),
    mainTeacherId: z.string().optional(),
    classLevel: z.string().min(1, "Veuillez sélectionner un niveau"),
  });

type ClassroomCreateFormData = z.infer<
  ReturnType<typeof createClassroomSchema>
>;

const CLASS_LEVELS = [
  // Collège
  { value: "SIXIEME", label: "6e" },
  { value: "CINQUIEME", label: "5e" },
  { value: "QUATRIEME", label: "4e" },
  { value: "TROISIEME", label: "3e" },

  // Lycée général/technologique
  { value: "SECONDE", label: "2nde" },
  { value: "PREMIERE", label: "1re" },
  { value: "TERMINALE", label: "Terminale" },

  // Lycée professionnel
  { value: "CAP1", label: "CAP 1ère année" },
  { value: "CAP2", label: "CAP 2e année" },
  { value: "BAC_PRO1", label: "Bac Pro 1ère année" },
  { value: "BAC_PRO2", label: "Bac Pro 2e année" },
  { value: "BAC_PRO3", label: "Bac Pro Terminale" },

  // BTS / IUT
  { value: "BTS1", label: "BTS 1ère année" },
  { value: "BTS2", label: "BTS 2e année" },
  { value: "BUT1", label: "BUT 1ère année" },
  { value: "BUT2", label: "BUT 2e année" },
  { value: "BUT3", label: "BUT 3e année" },

  // Autre
  { value: "AUTRE", label: "Autre" },
];

export default function CreateClassroomPage() {
  const router = useRouter();
  const { user } = useAuth();
  const [currentUserFull, setCurrentUserFull] = useState<UserFullDto | null>(
    null
  ); // On stocke les infos complètes de l'utilisateur
  const [establishments, setEstablishments] = useState<EstablishmentDto[]>([]);
  const [teachers, setTeachers] = useState<UserDto[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isSaving, setIsSaving] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
    control,
  } = useForm<ClassroomCreateFormData>({
    resolver: zodResolver(
      createClassroomSchema(user ? isTeacher(user) : false)
    ),
  });

  const watchedValues = watch();

  // Charger les données pour les selects
  useEffect(() => {
    const loadSelectData = async () => {
      try {
        setIsLoading(true);

        // Si c'est un enseignant, charger ses informations complètes pour récupérer l'établissement
        if (user && isTeacher(user)) {
          const userFullData = await userService.getFullById(user.id);
          setCurrentUserFull(userFullData);
          setIsLoading(false);
          return;
        }

        const [establishmentsData, teachersData] = await Promise.all([
          establishmentService.getAll(),
          userService.getAll(),
        ]);
        setEstablishments(establishmentsData);
        setTeachers(teachersData.filter((u) => u.role === "ROLE_TEACHER"));
      } catch (error) {
        console.error("Erreur chargement données:", error);
        toast.error("Erreur", {
          description: "Impossible de charger les données nécessaires.",
        });
      } finally {
        setIsLoading(false);
      }
    };
    loadSelectData();
  }, [user]);

  const handleSave = async (data: ClassroomCreateFormData) => {
    setIsSaving(true);
    try {
      const requestData: CreateClassroomRequest = {
        className: data.className,
        classLevel: data.classLevel,
        // Si c'est un enseignant, on récupère l'établissement depuis currentUserFull
        establishmentId:
          user && isTeacher(user) && currentUserFull?.establishment?.id
            ? currentUserFull.establishment.id
            : Number(data.establishmentId),
        mainTeacherId:
          user && isTeacher(user)
            ? user.id // L'enseignant connecté devient automatiquement le professeur principal
            : data.mainTeacherId
            ? Number(data.mainTeacherId)
            : undefined,
      };

      const newClassroom = await classroomService.create(requestData);

      toast.success("Classe créée avec succès !", {
        description: `La classe ${newClassroom.className} a été ajoutée.`,
      });

      router.push(WEB_ROUTES.HOME);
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

  return (
    <div className="min-h-screen bg-muted/20 py-8 flex items-center justify-center">
      <div className="container mx-auto px-4 max-w-2xl">
        <Link
          href={WEB_ROUTES.HOME}
          className="inline-flex items-center gap-2 text-muted-foreground hover:text-foreground transition-colors mb-4"
        >
          <ArrowLeft className="h-4 w-4" />
          Annuler et retourner à l'accueil
        </Link>

        <form onSubmit={handleSubmit(handleSave)}>
          <Card className="shadow-2xl shadow-primary/10">
            <CardHeader>
              <CardTitle className="flex items-center gap-3 text-2xl">
                <div className="p-2 bg-primary/10 rounded-full">
                  <BookOpen className="h-6 w-6 text-primary" />
                </div>
                Créer une nouvelle classe
              </CardTitle>
              <CardDescription>
                Remplissez les informations ci-dessous pour ajouter une nouvelle
                salle de classe.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6 pt-6">
              <div className="space-y-2">
                <Label htmlFor="className">Nom de la classe *</Label>
                <Input
                  id="className"
                  placeholder="Ex: 6ème B, Master 1 DevOps..."
                  {...register("className")}
                  className={errors.className ? "border-destructive" : ""}
                />
                {errors.className && (
                  <p className="text-sm text-destructive">
                    {errors.className.message}
                  </p>
                )}
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                {/* Afficher le champ établissement seulement si ce n'est pas un enseignant */}
                {!(user && isTeacher(user)) && (
                  <div className="space-y-2">
                    <Label htmlFor="establishmentId">Établissement *</Label>
                    <Controller
                      name="establishmentId"
                      control={control}
                      render={({ field }) => (
                        <Select
                          value={field.value}
                          onValueChange={field.onChange}
                        >
                          <SelectTrigger
                            className={
                              errors.establishmentId ? "border-destructive" : ""
                            }
                          >
                            <SelectValue>
                              {establishments.find(
                                (e) => e.id.toString() === field.value
                              )?.name || "Sélectionnez un établissement"}
                            </SelectValue>
                          </SelectTrigger>
                          <SelectContent>
                            {establishments.map((est) => (
                              <SelectItem
                                key={est.id}
                                value={est.id.toString()}
                              >
                                {est.name}
                              </SelectItem>
                            ))}
                          </SelectContent>
                        </Select>
                      )}
                    />
                    {errors.establishmentId && (
                      <p className="text-sm text-destructive">
                        {errors.establishmentId.message}
                      </p>
                    )}
                  </div>
                )}

                {/* Afficher l'établissement de l'enseignant en lecture seule */}
                {user && isTeacher(user) && currentUserFull?.establishment && (
                  <div className="space-y-2">
                    <Label>Établissement</Label>
                    <div className="flex items-center gap-2 p-3 bg-muted rounded-md">
                      <Building className="h-4 w-4 text-muted-foreground" />
                      <span className="text-sm font-medium">
                        {currentUserFull.establishment.name}
                      </span>
                    </div>
                  </div>
                )}

                <div className="space-y-2">
                  <Label htmlFor="classLevel">Niveau *</Label>
                  <Controller
                    name="classLevel"
                    control={control}
                    render={({ field }) => (
                      <Select
                        value={field.value}
                        onValueChange={field.onChange}
                      >
                        <SelectTrigger
                          className={
                            errors.classLevel ? "border-destructive" : ""
                          }
                        >
                          <SelectValue>
                            {CLASS_LEVELS.find((l) => l.value === field.value)
                              ?.label || "Sélectionnez un niveau"}
                          </SelectValue>
                        </SelectTrigger>
                        <SelectContent>
                          {CLASS_LEVELS.map((level) => (
                            <SelectItem key={level.value} value={level.value}>
                              {level.label}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    )}
                  />
                  {errors.classLevel && (
                    <p className="text-sm text-destructive">
                      {errors.classLevel.message}
                    </p>
                  )}
                </div>
              </div>

              {/* Champ professeur principal - conditionnel selon le rôle */}
              {user && isTeacher(user) ? (
                <div className="space-y-2">
                  <Label>Professeur principal</Label>
                  <div className="flex items-center gap-2 p-3 bg-muted rounded-md">
                    <GraduationCap className="h-4 w-4 text-muted-foreground" />
                    <span className="text-sm font-medium">
                      {user.username} (vous-même)
                    </span>
                  </div>
                </div>
              ) : (
                <div className="space-y-2">
                  <Label htmlFor="mainTeacherId">Professeur principal</Label>
                  <Controller
                    name="mainTeacherId"
                    control={control}
                    render={({ field }) => (
                      <Select
                        value={field.value}
                        onValueChange={field.onChange}
                      >
                        <SelectTrigger>
                          <SelectValue>
                            {field.value && field.value !== "null"
                              ? teachers.find(
                                  (t) => t.id.toString() === field.value
                                )?.username || "Assigner un professeur"
                              : "Assigner un professeur"}
                          </SelectValue>
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="null">Aucun</SelectItem>
                          {teachers.map((teacher) => (
                            <SelectItem
                              key={teacher.id}
                              value={teacher.id.toString()}
                            >
                              {teacher.username}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    )}
                  />
                </div>
              )}

              <div className="flex justify-end pt-4">
                <Button
                  type="submit"
                  disabled={isSaving}
                  className="gap-2 w-full md:w-auto"
                >
                  {isSaving ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Création en cours...
                    </>
                  ) : (
                    <>
                      <Save className="h-4 w-4" />
                      Créer la classe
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
