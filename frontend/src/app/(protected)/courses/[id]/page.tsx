"use client";

import { useState, useEffect } from "react";
import { useParams, useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { courseService } from "@/services/course.service";
import { classroomService } from "@/services/classroom.service";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Textarea } from "@/components/ui/textarea";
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
import { Badge } from "@/components/ui/badge";
import { toast } from "sonner";
import {
  BookOpen,
  Edit,
  Save,
  X,
  ArrowLeft,
  Loader2,
  Users,
  Clock,
  GraduationCap,
  Building,
  Calendar,
  AlertCircle,
  CheckCircle,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import type { CourseDto, UpdateCourseRequest } from "@/dto/course.dto";
import type { ClassroomDto } from "@/dto/classroom.dto";

// Schéma de validation pour la mise à jour du cours
const courseUpdateSchema = z.object({
  courseName: z.string().min(3, "Le titre doit contenir au moins 3 caractères"),
  classroomId: z.string().min(1, "Veuillez sélectionner une classe"),
});

type CourseUpdateFormData = z.infer<typeof courseUpdateSchema>;

const COURSE_LEVELS = [
  { value: "DEBUTANT", label: "Débutant" },
  { value: "INTERMEDIAIRE", label: "Intermédiaire" },
  { value: "AVANCE", label: "Avancé" },
  { value: "EXPERT", label: "Expert" },
];

export default function CourseDetailPage() {
  const params = useParams();
  const router = useRouter();
  const courseId = params.id as string;

  const [course, setCourse] = useState<CourseDto | null>(null);
  const [classrooms, setClassrooms] = useState<ClassroomDto[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [isSaving, setIsSaving] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
    reset,
  } = useForm<CourseUpdateFormData>({
    resolver: zodResolver(courseUpdateSchema),
    defaultValues: {
      courseName: "",
      classroomId: "",
    },
  });

  const watchedValues = watch();

  // Charger les données du cours
  useEffect(() => {
    const loadCourseData = async () => {
      try {
        setIsLoading(true);
        const [courseData, classroomsData] = await Promise.all([
          courseService.getById(Number(courseId)),
          classroomService.getAll(),
        ]);

        setCourse(courseData);
        setClassrooms(classroomsData);

        // Trouver l'ID de la classe correspondant au nom de la classe du cours
        const matchingClassroom = classroomsData.find(
          (c) => c.className === courseData.classroomName
        );

        // Pré-remplir le formulaire
        reset({
          courseName: courseData.courseName,
          classroomId: matchingClassroom ? matchingClassroom.id.toString() : "",
        });
      } catch (error: any) {
        console.error("Erreur lors du chargement:", error);
        setError(error.message || "Erreur lors du chargement du cours");
      } finally {
        setIsLoading(false);
      }
    };

    if (courseId) {
      loadCourseData();
    }
  }, [courseId, reset]);

  const handleEdit = () => {
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    // Restaurer les valeurs originales
    if (course) {
      const matchingClassroom = classrooms.find(
        (c) => c.className === course.classroomName
      );
      reset({
        courseName: course.courseName,
        classroomId: matchingClassroom ? matchingClassroom.id.toString() : "",
      });
    }
  };

  const handleSave = async (data: CourseUpdateFormData) => {
    setIsSaving(true);
    try {
      const updateData: UpdateCourseRequest = {
        courseName: data.courseName,
        classroomId: Number(data.classroomId),
      };

      const updatedCourse = await courseService.update(
        Number(courseId),
        updateData
      );
      setCourse(updatedCourse);

      toast.success("Cours mis à jour avec succès !", {
        description: `${data.courseName} a été modifié.`,
      });

      setIsEditing(false);
    } catch (error: any) {
      console.error("Erreur lors de la mise à jour:", error);
      toast.error("Erreur lors de la mise à jour", {
        description:
          error.message ||
          "Une erreur est survenue lors de la mise à jour du cours.",
      });
    } finally {
      setIsSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!confirm("Êtes-vous sûr de vouloir supprimer ce cours ?")) {
      return;
    }

    try {
      await courseService.delete(Number(courseId));
      toast.success("Cours supprimé avec succès !");
      router.push(WEB_ROUTES.HOME);
    } catch (error: any) {
      console.error("Erreur lors de la suppression:", error);
      toast.error("Erreur lors de la suppression", {
        description:
          error.message ||
          "Une erreur est survenue lors de la suppression du cours.",
      });
    }
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-background via-background to-muted/20 py-8">
        <div className="container mx-auto px-4 max-w-4xl">
          <div className="flex items-center justify-center h-64">
            <div className="flex items-center gap-2">
              <Loader2 className="h-6 w-6 animate-spin" />
              <span>Chargement du cours...</span>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (error || !course) {
    return (
      <div className="min-h-screen bg-gradient-to-br from-background via-background to-muted/20 py-8">
        <div className="container mx-auto px-4 max-w-4xl">
          <Alert className="border-destructive">
            <AlertCircle className="h-4 w-4" />
            <AlertDescription>{error || "Cours introuvable"}</AlertDescription>
          </Alert>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gradient-to-br from-background via-background to-muted/20 py-8">
      <div className="container mx-auto px-4 max-w-4xl">
        {/* Header */}
        <div className="mb-8">
          <Link
            href={WEB_ROUTES.HOME}
            className="inline-flex items-center gap-2 text-muted-foreground hover:text-foreground transition-colors mb-4"
          >
            <ArrowLeft className="h-4 w-4" />
            Retour à l'accueil
          </Link>

          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="p-2 bg-primary/10 rounded-full">
                <BookOpen className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h1 className="text-3xl font-bold">{course.courseName}</h1>
                <p className="text-muted-foreground">
                  Détails et configuration du cours
                </p>
              </div>
            </div>

            <div className="flex items-center gap-2">
              {!isEditing ? (
                <Button
                  onClick={handleEdit}
                  variant="outline"
                  className="gap-2"
                >
                  <Edit className="h-4 w-4" />
                  Modifier
                </Button>
              ) : (
                <>
                  <Button
                    onClick={handleCancel}
                    variant="outline"
                    className="gap-2"
                  >
                    <X className="h-4 w-4" />
                    Annuler
                  </Button>
                  <Button
                    onClick={handleSubmit(handleSave)}
                    disabled={isSaving}
                    className="gap-2"
                  >
                    {isSaving ? (
                      <>
                        <Loader2 className="h-4 w-4 animate-spin" />
                        Sauvegarde...
                      </>
                    ) : (
                      <>
                        <Save className="h-4 w-4" />
                        Sauvegarder
                      </>
                    )}
                  </Button>
                </>
              )}
            </div>
          </div>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
          {/* Informations principales */}
          <div className="lg:col-span-2 space-y-6">
            <Card className="shadow-lg">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <BookOpen className="h-5 w-5" />
                  Informations du cours
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-6">
                {isEditing ? (
                  <form
                    onSubmit={handleSubmit(handleSave)}
                    className="space-y-4"
                  >
                    <div className="space-y-2">
                      <Label htmlFor="courseName">Titre du cours *</Label>
                      <Input
                        id="courseName"
                        {...register("courseName")}
                        className={
                          errors.courseName ? "border-destructive" : ""
                        }
                      />
                      {errors.courseName && (
                        <p className="text-sm text-destructive">
                          {errors.courseName.message}
                        </p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="classroomId">Classe *</Label>
                      <Select
                        value={watchedValues.classroomId}
                        onValueChange={(value) => {
                          setValue("classroomId", value);
                        }}
                      >
                        <SelectTrigger
                          className={
                            errors.classroomId ? "border-destructive" : ""
                          }
                        >
                          <SelectValue>
                            {watchedValues.classroomId
                              ? (() => {
                                  const classroom = classrooms.find(
                                    (c) =>
                                      c.id.toString() ===
                                      watchedValues.classroomId
                                  );
                                  return classroom
                                    ? `${classroom.className} - ${classroom.classLevel}`
                                    : "Sélectionnez une classe";
                                })()
                              : "Sélectionnez une classe"}
                          </SelectValue>
                        </SelectTrigger>
                        <SelectContent>
                          {classrooms.map((classroom) => (
                            <SelectItem
                              key={classroom.id}
                              value={classroom.id.toString()}
                            >
                              {classroom.className} - {classroom.classLevel}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                      {errors.classroomId && (
                        <p className="text-sm text-destructive">
                          {errors.classroomId.message}
                        </p>
                      )}
                    </div>
                  </form>
                ) : (
                  <div className="space-y-4">
                    <div>
                      <Label className="text-sm font-medium text-muted-foreground">
                        Titre
                      </Label>
                      <p className="text-lg font-medium">{course.courseName}</p>
                    </div>

                    <div>
                      <Label className="text-sm font-medium text-muted-foreground">
                        Classe
                      </Label>
                      <div className="flex flex-wrap gap-2 mt-1">
                        {course.classroomName ? (
                          (() => {
                            const classroom = classrooms.find(
                              (c) => c.className === course.classroomName
                            );
                            return (
                              <Badge variant="secondary">
                                {classroom
                                  ? `${classroom.className} - ${classroom.classLevel}`
                                  : course.classroomName}
                              </Badge>
                            );
                          })()
                        ) : (
                          <span className="text-sm text-muted-foreground">
                            Aucune salle assignée
                          </span>
                        )}
                      </div>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Actions rapides */}
            <Card className="shadow-lg">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <GraduationCap className="h-5 w-5" />
                  Actions rapides
                </CardTitle>
                <CardDescription>
                  Gérer le contenu et les ressources du cours
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                  <Button variant="outline" className="gap-2">
                    <BookOpen className="h-4 w-4" />
                    Ajouter un chapitre
                  </Button>
                  <Button variant="outline" className="gap-2">
                    <Users className="h-4 w-4" />
                    Gérer les étudiants
                  </Button>
                  <Button variant="outline" className="gap-2">
                    <Clock className="h-4 w-4" />
                    Planifier une session
                  </Button>
                  <Button variant="outline" className="gap-2">
                    <GraduationCap className="h-4 w-4" />
                    Créer un exercice
                  </Button>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Sidebar */}
          <div className="space-y-6">
            {/* Statuts et métadonnées */}
            <Card className="shadow-lg">
              <CardHeader>
                <CardTitle className="text-lg">Statuts</CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">Statut</span>
                  <Badge
                    variant="default"
                    className="bg-green-100 text-green-800"
                  >
                    <CheckCircle className="h-3 w-3 mr-1" />
                    Actif
                  </Badge>
                </div>

                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">
                    ID du cours
                  </span>
                  <span className="text-sm font-mono">{course.id}</span>
                </div>

                <div className="flex items-center justify-between">
                  <span className="text-sm text-muted-foreground">
                    Enseignant
                  </span>
                  <span className="text-sm">
                    {course.teacherUsername || "Non assigné"}
                  </span>
                </div>
              </CardContent>
            </Card>

            {/* Actions dangereuses */}
            <Card className="shadow-lg border-destructive/20">
              <CardHeader>
                <CardTitle className="text-lg text-destructive">
                  Actions dangereuses
                </CardTitle>
                <CardDescription>
                  Ces actions sont irréversibles
                </CardDescription>
              </CardHeader>
              <CardContent>
                <Button
                  onClick={handleDelete}
                  variant="destructive"
                  className="w-full gap-2"
                >
                  <X className="h-4 w-4" />
                  Supprimer le cours
                </Button>
              </CardContent>
            </Card>
          </div>
        </div>
      </div>
    </div>
  );
}
