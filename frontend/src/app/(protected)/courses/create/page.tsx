"use client";

import { useState, useEffect } from "react";
import { useRouter, useSearchParams } from "next/navigation";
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
import { toast } from "sonner";
import {
  BookOpen,
  Users,
  Calendar,
  ArrowLeft,
  Loader2,
  CheckCircle,
  AlertCircle,
  Clock,
  GraduationCap,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import type { CreateCourseRequest } from "@/dto/course.dto";
import type { ClassroomDto } from "@/dto/classroom.dto";

// Schéma de validation pour le cours
const courseSchema = z.object({
  courseName: z.string().min(3, "Le titre doit contenir au moins 3 caractères"),
  classroomId: z.string().min(1, "Veuillez sélectionner une classe"),
});

type CourseFormData = z.infer<typeof courseSchema>;

const COURSE_DURATIONS = [
  { value: "30", label: "30 minutes" },
  { value: "45", label: "45 minutes" },
  { value: "60", label: "1 heure" },
  { value: "90", label: "1h30" },
  { value: "120", label: "2 heures" },
  { value: "180", label: "3 heures" },
];

const COURSE_LEVELS = [
  { value: "DEBUTANT", label: "Débutant" },
  { value: "INTERMEDIAIRE", label: "Intermédiaire" },
  { value: "AVANCE", label: "Avancé" },
  { value: "EXPERT", label: "Expert" },
];

export default function CreateCoursePage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const [isLoading, setIsLoading] = useState(false);
  const [classrooms, setClassrooms] = useState<ClassroomDto[]>([]);

  // Récupérer les paramètres de l'URL
  const preselectedClassroomId = searchParams.get("classroomId");
  const preselectedClassroomName = searchParams.get("classroomName");

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
  } = useForm<CourseFormData>({
    resolver: zodResolver(courseSchema),
    defaultValues: {
      courseName: "",
      classroomId: "",
    },
  });

  const watchedValues = watch();

  // Charger les salles de classe disponibles
  useEffect(() => {
    const loadClassrooms = async () => {
      try {
        const data = await classroomService.getAll();
        setClassrooms(data);

        // Pré-sélectionner la classe si elle est fournie dans l'URL
        if (preselectedClassroomId) {
          setValue("classroomId", preselectedClassroomId);
        }
      } catch (error) {
        console.error("Erreur lors du chargement des salles:", error);
        toast.error("Erreur lors du chargement des salles de classe");
      }
    };
    loadClassrooms();
  }, [preselectedClassroomId, setValue]);

  const onSubmit = async (data: CourseFormData) => {
    setIsLoading(true);
    try {
      const courseData: CreateCourseRequest = {
        courseName: data.courseName,
        classroomId: Number(data.classroomId),
      };

      const createdCourse = await courseService.create(courseData);

      toast.success("Cours créé avec succès !", {
        description: `${data.courseName} a été ajouté à la plateforme.`,
      });

      // Rediriger vers la page de détail de la classe si on vient de là, sinon vers le cours
      if (preselectedClassroomId) {
        router.push(WEB_ROUTES.CLASSROOMS.DETAIL(preselectedClassroomId));
      } else {
        router.push(WEB_ROUTES.COURSES.DETAIL(createdCourse.id));
      }
    } catch (error: any) {
      console.error("Erreur lors de la création:", error);
      toast.error("Erreur lors de la création", {
        description:
          error.message ||
          "Une erreur est survenue lors de la création du cours.",
      });
    } finally {
      setIsLoading(false);
    }
  };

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
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary/10 rounded-full">
              <BookOpen className="h-6 w-6 text-primary" />
            </div>
            <div>
              <h1 className="text-3xl font-bold">Créer un nouveau cours</h1>
              <p className="text-muted-foreground">
                Ajoutez un nouveau cours à la plateforme Sphere
              </p>
            </div>
          </div>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-8">
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <BookOpen className="h-5 w-5" />
                Informations du cours
              </CardTitle>
              <CardDescription>
                Renseignez les informations de base du cours
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <div className="space-y-2">
                <Label htmlFor="courseName">Titre du cours *</Label>
                <Input
                  id="courseName"
                  placeholder="Ex: Introduction à la programmation Java"
                  {...register("courseName")}
                  className={errors.courseName ? "border-destructive" : ""}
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
                    console.log("Selected value:", value);
                    setValue("classroomId", value);
                  }}
                >
                  <SelectTrigger
                    className={errors.classroomId ? "border-destructive" : ""}
                  >
                    <SelectValue>
                      {watchedValues.classroomId
                        ? classrooms.find(
                            (c) => c.id.toString() === watchedValues.classroomId
                          )?.className +
                          " - " +
                          classrooms.find(
                            (c) => c.id.toString() === watchedValues.classroomId
                          )?.classLevel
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

              <Alert className="border-blue-200 bg-blue-50">
                <AlertCircle className="h-4 w-4 text-blue-600" />
                <AlertDescription className="text-blue-800">
                  <strong>Note :</strong> Vous pourrez ajouter des chapitres,
                  exercices et quiz après la création du cours.
                </AlertDescription>
              </Alert>

              <div className="flex justify-end">
                <Button type="submit" disabled={isLoading} className="gap-2">
                  {isLoading ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Création en cours...
                    </>
                  ) : (
                    <>
                      <BookOpen className="h-4 w-4" />
                      Créer le cours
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
