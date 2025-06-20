"use client";

import { useState, useEffect } from "react";
import { useParams, useRouter } from "next/navigation";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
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
  Building2,
  MapPin,
  Users,
  ArrowLeft,
  Loader2,
  Edit,
  Save,
  X,
  CheckCircle,
  AlertCircle,
  Calendar,
  GraduationCap,
} from "lucide-react";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";
import type { EstablishmentDto } from "@/dto/establishment.dto";
import type { UpdateEstablishmentRequest } from "@/dto/establishment.dto";

// Schéma de validation pour l'édition
const establishmentEditSchema = z.object({
  name: z.string().min(2, "Le nom doit contenir au moins 2 caractères"),
  type: z.string().min(1, "Veuillez sélectionner un type"),
  // Adresse
  street: z.string().min(5, "L'adresse doit contenir au moins 5 caractères"),
  postalCode: z.string().min(4, "Code postal invalide"),
  city: z.string().min(2, "La ville doit contenir au moins 2 caractères"),
  country: z.string().min(2, "Le pays doit contenir au moins 2 caractères"),
});

type EstablishmentEditData = z.infer<typeof establishmentEditSchema>;

const ESTABLISHMENT_TYPES = [
  { value: "COLLEGE", label: "Collège" },
  { value: "LYCEE_GENERAL", label: "Lycée général" },
  { value: "LYCEE_TECHNOLOGIQUE", label: "Lycée technologique" },
  { value: "LYCEE_PROFESSIONNEL", label: "Lycée professionnel" },
  { value: "BTS", label: "BTS" },
  { value: "IUT", label: "IUT" },
  { value: "CFA", label: "CFA" },
  { value: "AUTRE", label: "Autre" },
];

export default function EstablishmentDetailPage() {
  const params = useParams();
  const router = useRouter();
  const [establishment, setEstablishment] = useState<EstablishmentDto | null>(
    null
  );
  const [isLoading, setIsLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  const {
    register,
    handleSubmit,
    formState: { errors },
    setValue,
    watch,
    reset,
  } = useForm<EstablishmentEditData>({
    resolver: zodResolver(establishmentEditSchema),
  });

  const watchedValues = watch();

  // Charger les données de l'établissement
  useEffect(() => {
    const loadEstablishment = async () => {
      if (!params.id) return;

      try {
        const data = await establishmentService.getById(Number(params.id));
        setEstablishment(data);

        // Pré-remplir le formulaire
        reset({
          name: data.name,
          type: data.type,
          street: data.address?.street || "",
          postalCode: data.address?.postalCode || "",
          city: data.address?.city || "",
          country: data.address?.country || "",
        });
      } catch (error: any) {
        console.error("Erreur lors du chargement:", error);
        toast.error("Erreur lors du chargement", {
          description:
            error.message ||
            "Impossible de charger les détails de l'établissement.",
        });
        router.push(WEB_ROUTES.HOME);
      } finally {
        setIsLoading(false);
      }
    };

    loadEstablishment();
  }, [params.id, reset, router]);

  const onSubmit = async (data: EstablishmentEditData) => {
    if (!establishment) return;

    setIsSaving(true);
    try {
      const updateData: UpdateEstablishmentRequest = {
        name: data.name,
        type: data.type,
        address: {
          street: data.street,
          postalCode: data.postalCode,
          city: data.city,
          country: data.country,
        },
      };

      const updatedEstablishment = await establishmentService.update(
        establishment.id,
        updateData
      );
      setEstablishment(updatedEstablishment);
      setIsEditing(false);

      toast.success("Établissement mis à jour avec succès !", {
        description: `${data.name} a été modifié.`,
      });
    } catch (error: any) {
      console.error("Erreur lors de la mise à jour:", error);
      toast.error("Erreur lors de la mise à jour", {
        description:
          error.message ||
          "Une erreur est survenue lors de la modification de l'établissement.",
      });
    } finally {
      setIsSaving(false);
    }
  };

  const handleEdit = () => {
    setIsEditing(true);
  };

  const handleCancel = () => {
    setIsEditing(false);
    // Restaurer les valeurs originales
    if (establishment) {
      reset({
        name: establishment.name,
        type: establishment.type,
        street: establishment.address?.street || "",
        postalCode: establishment.address?.postalCode || "",
        city: establishment.address?.city || "",
        country: establishment.address?.country || "",
      });
    }
  };

  if (isLoading) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="flex flex-col items-center gap-4">
          <Loader2 className="h-8 w-8 animate-spin text-primary" />
          <p className="text-muted-foreground">
            Chargement de l'établissement...
          </p>
        </div>
      </div>
    );
  }

  if (!establishment) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="text-center">
          <AlertCircle className="h-12 w-12 text-destructive mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">
            Établissement non trouvé
          </h2>
          <p className="text-muted-foreground mb-4">
            L'établissement que vous recherchez n'existe pas ou a été supprimé.
          </p>
          <Link href={WEB_ROUTES.HOME}>
            <Button>Retour à l'accueil</Button>
          </Link>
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
                <Building2 className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h1 className="text-3xl font-bold">{establishment.name}</h1>
                <p className="text-muted-foreground">
                  {ESTABLISHMENT_TYPES.find(
                    (t) => t.value === establishment.type
                  )?.label || establishment.type}
                </p>
              </div>
            </div>

            {!isEditing && (
              <Button onClick={handleEdit} className="gap-2">
                <Edit className="h-4 w-4" />
                Modifier
              </Button>
            )}
          </div>
        </div>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-8">
          {/* Informations générales */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <GraduationCap className="h-5 w-5" />
                Informations générales
              </CardTitle>
              <CardDescription>
                Détails de base de l'établissement
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <div className="space-y-2">
                <Label htmlFor="name">Nom de l'établissement *</Label>
                {isEditing ? (
                  <>
                    <Input
                      id="name"
                      placeholder="Ex: Lycée Victor Hugo"
                      {...register("name")}
                      className={errors.name ? "border-destructive" : ""}
                    />
                    {errors.name && (
                      <p className="text-sm text-destructive">
                        {errors.name.message}
                      </p>
                    )}
                  </>
                ) : (
                  <p className="text-lg font-medium">{establishment.name}</p>
                )}
              </div>

              <div className="space-y-2">
                <Label htmlFor="type">Type d'établissement *</Label>
                {isEditing ? (
                  <>
                    <Select
                      value={watchedValues.type}
                      onValueChange={(value) => setValue("type", value)}
                    >
                      <SelectTrigger
                        className={errors.type ? "border-destructive" : ""}
                      >
                        <SelectValue>
                          {watchedValues.type
                            ? ESTABLISHMENT_TYPES.find(
                                (t) => t.value === watchedValues.type
                              )?.label
                            : "Sélectionnez un type"}
                        </SelectValue>
                      </SelectTrigger>
                      <SelectContent>
                        {ESTABLISHMENT_TYPES.map((type) => (
                          <SelectItem key={type.value} value={type.value}>
                            {type.label}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    {errors.type && (
                      <p className="text-sm text-destructive">
                        {errors.type.message}
                      </p>
                    )}
                  </>
                ) : (
                  <p className="text-lg font-medium">
                    {ESTABLISHMENT_TYPES.find(
                      (t) => t.value === establishment.type
                    )?.label || establishment.type}
                  </p>
                )}
              </div>
            </CardContent>
          </Card>

          {/* Adresse */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <MapPin className="h-5 w-5" />
                Adresse de l'établissement
              </CardTitle>
              <CardDescription>Localisation de l'établissement</CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <div className="space-y-2">
                <Label htmlFor="street">Adresse *</Label>
                {isEditing ? (
                  <>
                    <Input
                      id="street"
                      placeholder="Ex: 123 Rue de la République"
                      {...register("street")}
                      className={errors.street ? "border-destructive" : ""}
                    />
                    {errors.street && (
                      <p className="text-sm text-destructive">
                        {errors.street.message}
                      </p>
                    )}
                  </>
                ) : (
                  <p className="text-lg font-medium">
                    {establishment.address?.street}
                  </p>
                )}
              </div>

              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                <div className="space-y-2">
                  <Label htmlFor="postalCode">Code postal *</Label>
                  {isEditing ? (
                    <>
                      <Input
                        id="postalCode"
                        placeholder="Ex: 75001"
                        {...register("postalCode")}
                        className={
                          errors.postalCode ? "border-destructive" : ""
                        }
                      />
                      {errors.postalCode && (
                        <p className="text-sm text-destructive">
                          {errors.postalCode.message}
                        </p>
                      )}
                    </>
                  ) : (
                    <p className="text-lg font-medium">
                      {establishment.address?.postalCode}
                    </p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="city">Ville *</Label>
                  {isEditing ? (
                    <>
                      <Input
                        id="city"
                        placeholder="Ex: Paris"
                        {...register("city")}
                        className={errors.city ? "border-destructive" : ""}
                      />
                      {errors.city && (
                        <p className="text-sm text-destructive">
                          {errors.city.message}
                        </p>
                      )}
                    </>
                  ) : (
                    <p className="text-lg font-medium">
                      {establishment.address?.city}
                    </p>
                  )}
                </div>
              </div>

              <div className="space-y-2">
                <Label htmlFor="country">Pays *</Label>
                {isEditing ? (
                  <>
                    <Input
                      id="country"
                      placeholder="Ex: France"
                      {...register("country")}
                      className={errors.country ? "border-destructive" : ""}
                    />
                    {errors.country && (
                      <p className="text-sm text-destructive">
                        {errors.country.message}
                      </p>
                    )}
                  </>
                ) : (
                  <p className="text-lg font-medium">
                    {establishment.address?.country}
                  </p>
                )}
              </div>
            </CardContent>
          </Card>

          {/* Informations supplémentaires */}
          <Card className="shadow-lg">
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Users className="h-5 w-5" />
                Informations supplémentaires
              </CardTitle>
              <CardDescription>
                Détails complémentaires sur l'établissement
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
                <div className="space-y-2">
                  <Label>Identifiant</Label>
                  <p className="text-lg font-mono bg-muted px-3 py-2 rounded">
                    #{establishment.id}
                  </p>
                </div>
                <div className="space-y-2">
                  <Label>Gestionnaires</Label>
                  <p className="text-lg font-medium">
                    {establishment.managerIds?.length || 0} gestionnaire(s)
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Actions d'édition */}
          {isEditing && (
            <Card className="shadow-lg border-primary/20">
              <CardContent className="pt-6">
                <Alert className="border-blue-200 bg-blue-50 mb-6">
                  <AlertCircle className="h-4 w-4 text-blue-600" />
                  <AlertDescription className="text-blue-800">
                    <strong>Mode édition :</strong> Modifiez les informations de
                    l'établissement ci-dessus.
                  </AlertDescription>
                </Alert>

                <div className="flex justify-end gap-3">
                  <Button
                    type="button"
                    variant="outline"
                    onClick={handleCancel}
                    className="gap-2"
                  >
                    <X className="h-4 w-4" />
                    Annuler
                  </Button>
                  <Button type="submit" disabled={isSaving} className="gap-2">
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
                </div>
              </CardContent>
            </Card>
          )}
        </form>
      </div>
    </div>
  );
}
