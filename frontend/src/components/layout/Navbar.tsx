"use client";

import { useAuth } from "@/hooks/useAuth";
import { usePathname, useRouter } from "next/navigation";
import { NavTabs } from "@/components/layout/NavTabs";
import { UserActions } from "@/components/layout/UserActions";
import { WelcomeText } from "@/components/layout/WelcomeText";
import { WEB_ROUTES } from "@/constants/routes";

export function Navbar() {
  const { user, isLoading } = useAuth();
  const pathname = usePathname();
  const router = useRouter();
  return (
    <nav className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 sticky top-0 z-50">
      <div className="container mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex h-16 items-center justify-between">
          {/* Logo et navigation */}
          <div className="flex items-center space-x-8">
            <div className="flex-shrink-0">
              <img
                src="/logo/38.svg"
                alt="Sphere Logo"
                className="h-auto w-auto max-h-[42px] cursor-pointer"
                onClick={() => router.push(WEB_ROUTES.HOME)}
              />
            </div>

            {/* Onglets de navigation - visible seulement si connecté */}
            {user && <NavTabs user={user} pathname={pathname} />}
          </div>

          {/* Actions utilisateur */}
          <div className="flex items-center space-x-4">
            {!isLoading && (
              <>
                <WelcomeText user={user} />
                <UserActions user={user} />
              </>
            )}
          </div>
        </div>
      </div>
    </nav>
  );
}
