"use client";

import { useParams, useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { useForm, FormProvider } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { userFormSchema, UserFormValues } from "@/models/user.model";
import { userService } from "@/services/user.service";
import { addressService } from "@/services/address.service";
import { useAuth } from "@/hooks/useAuth";
import { isAdmin } from "@/lib/roles";
import UserForm from "@/components/forms/UserForm";
import { toast } from "sonner";
import {
  Card,
  CardContent,
  CardHeader,
  CardTitle,
  CardDescription,
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import {
  AlertDialog,
  AlertDialogTrigger,
  AlertDialogContent,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogCancel,
  AlertDialogAction,
} from "@/components/ui/alert-dialog";
import { Trash2, Pencil } from "lucide-react";

export default function UserDetailPage() {
  const { id } = useParams();
  const router = useRouter();
  const { user: currentUser, isLoading: isAuthLoading, logout } = useAuth();
  const [isLoading, setIsLoading] = useState(true);
  const [isEditing, setIsEditing] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);

  const form = useForm<UserFormValues>({
    resolver: zodResolver(userFormSchema),
    defaultValues: { username: "", addresses: [] },
  });

  const canEdit =
    (currentUser && typeof id === "string" && +id === currentUser.id) ||
    isAdmin(currentUser);

  const loadUser = async () => {
    if (!id) return;
    const data = await userService.getFullById(+id);
    form.reset({
      username: data.username,
      addresses: data.addresses ?? [],
    });
  };

  useEffect(() => {
    if (!isAuthLoading && currentUser) {
      loadUser().finally(() => setIsLoading(false));
    }
  }, [id, isAuthLoading, currentUser]);

  const handleCancel = () => {
    loadUser();
  };

  const handleRemoveAddress = async (addressId?: number) => {
    if (addressId) {
      try {
        await addressService.delete(addressId);
        toast.success("Adresse supprimée");
      } catch {
        toast.error("Erreur lors de la suppression");
      }
    }
  };

  const handleSubmit = async (values: UserFormValues) => {
    if (!id) return;
    try {
      // Mise à jour du nom d'utilisateur
      await userService.update(+id, { username: values.username });

      // Gestion des adresses
      const existingAddresses = form.getValues("addresses");
      for (const address of values.addresses) {
        if (address.id) {
          // Mise à jour d'une adresse existante
          await addressService.update(address.id, {
            street: address.street,
            postalCode: address.postalCode,
            city: address.city,
            country: address.country,
          });
        } else {
          // Création d'une nouvelle adresse
          await addressService.create({
            street: address.street,
            postalCode: address.postalCode,
            city: address.city,
            country: address.country,
            userId: +id,
          });
        }
      }

      // Suppression des adresses qui ne sont plus présentes
      const removedAddresses = existingAddresses.filter(
        (oldAddr) =>
          oldAddr.id &&
          !values.addresses.find((newAddr) => newAddr.id === oldAddr.id)
      );

      for (const address of removedAddresses) {
        if (address.id) {
          await addressService.delete(address.id);
        }
      }

      toast.success("Profil mis à jour");
      setIsEditing(false);
      await loadUser();
    } catch (err: any) {
      if (err.response?.status === 409)
        toast.error("Nom d'utilisateur déjà utilisé");
      else toast.error("Erreur lors de la mise à jour");
    }
  };

  const handleDelete = async () => {
    if (!id) return;
    try {
      await userService.delete(+id);
      toast.success("Utilisateur supprimé");
      setShowDeleteDialog(false);

      // Si l'utilisateur supprime son propre compte, déconnecter
      if (currentUser?.id === +id) {
        logout();
      } else {
        router.push("/users");
      }
    } catch {
      toast.error("Erreur lors de la suppression");
    }
  };

  if (isAuthLoading || isLoading)
    return <div className="text-center py-20">Chargement...</div>;

  return (
    <div className="container max-w-4xl mx-auto py-8 px-4">
      <Card>
        <CardHeader className="flex justify-between">
          <div>
            <CardTitle className="text-2xl">Profil Utilisateur</CardTitle>
            <CardDescription>Gérez les infos et adresses</CardDescription>
          </div>
          {canEdit && (
            <div className="flex gap-2">
              {!isEditing && (
                <Button
                  variant="outline"
                  size="icon"
                  onClick={() => setIsEditing(true)}
                >
                  <Pencil className="h-4 w-4" />
                </Button>
              )}
              <AlertDialog
                open={showDeleteDialog}
                onOpenChange={setShowDeleteDialog}
              >
                <AlertDialogTrigger asChild>
                  <Button variant="destructive" size="icon">
                    <Trash2 className="h-4 w-4" />
                  </Button>
                </AlertDialogTrigger>
                <AlertDialogContent>
                  <AlertDialogHeader>
                    <AlertDialogTitle>
                      Confirmer la suppression
                    </AlertDialogTitle>
                    <AlertDialogDescription>
                      Cette action est irréversible. Le compte sera supprimé.
                    </AlertDialogDescription>
                  </AlertDialogHeader>
                  <AlertDialogFooter>
                    <AlertDialogCancel
                      onClick={() => setShowDeleteDialog(false)}
                    >
                      Annuler
                    </AlertDialogCancel>
                    <AlertDialogAction onClick={handleDelete}>
                      Supprimer
                    </AlertDialogAction>
                  </AlertDialogFooter>
                </AlertDialogContent>
              </AlertDialog>
            </div>
          )}
        </CardHeader>
        <CardContent>
          <FormProvider {...form}>
            <form
              onSubmit={form.handleSubmit(handleSubmit)}
              className="space-y-6"
            >
              <UserForm
                canEdit={canEdit}
                isEditing={isEditing}
                onRemoveAddress={handleRemoveAddress}
                onCancel={() => {
                  setIsEditing(false);
                  handleCancel();
                }}
              />
            </form>
          </FormProvider>
        </CardContent>
      </Card>
    </div>
  );
}
