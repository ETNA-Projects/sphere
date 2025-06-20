"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { userService } from "@/services/user.service";
import type { UserDto } from "@/dto/user.dto";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { UserPlus } from "lucide-react";
import { useAuth } from "@/hooks/useAuth";
import { isAdmin } from "@/lib/roles";
import { WEB_ROUTES } from "@/constants/routes";

export default function UserListPage() {
  const [users, setUsers] = useState<UserDto[]>([]);
  const [loading, setLoading] = useState(true);
  const { user: currentUser } = useAuth();

  useEffect(() => {
    const fetchUsers = async () => {
      try {
        const data = await userService.getAll();
        setUsers(data);
      } finally {
        setLoading(false);
      }
    };

    fetchUsers();
  }, []);

  const handleDelete = async (id: number) => {
    await userService.delete(id);
    setUsers((prev) => prev.filter((u) => u.id !== id));
  };

  if (loading) return <p className="text-center mt-10">Chargement...</p>;

  return (
    <div className="max-w-5xl mx-auto px-4 py-8 relative">
      <div className="flex justify-between items-center mb-10">
        <h1 className="text-3xl font-bold">Utilisateurs</h1>
        {currentUser && isAdmin(currentUser) && (
          <Link href={WEB_ROUTES.USER_CREATE}>
            <Button className="bg-gradient-to-r from-blue-600 to-indigo-600 hover:from-blue-700 hover:to-indigo-700 text-white shadow-lg hover:shadow-xl transition-all duration-200">
              <UserPlus className="h-4 w-4 mr-2" />
              Créer un utilisateur
            </Button>
          </Link>
        )}
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {users.map((user) => (
          <Card
            key={user.id}
            className="shadow-md border bg-background hover:shadow-lg transition-shadow duration-200"
          >
            <CardHeader>
              <CardTitle className="text-lg">
                <Link
                  href={`/users/${user.id}`}
                  className="hover:underline underline-offset-4 text-blue-600 hover:text-blue-800 transition-colors"
                >
                  {user.username}
                </Link>
              </CardTitle>
              <p className="text-sm text-muted-foreground">{user.role}</p>
            </CardHeader>
          </Card>
        ))}
      </div>

      {users.length === 0 && !loading && (
        <div className="text-center py-12">
          <p className="text-muted-foreground text-lg">
            Aucun utilisateur trouvé
          </p>
        </div>
      )}
    </div>
  );
}
