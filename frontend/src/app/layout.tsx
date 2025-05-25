import "./globals.css";
import type { Metadata } from "next";
import { Providers } from "./providers";
import { Toaster } from "sonner";
import { Navbar } from "@/components/layout/Navbar";

export const metadata: Metadata = {
  title: "Sphere",
  description: "Application éducative intelligente",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="fr">
      <body>
        <Providers>
          <div className="min-h-screen bg-background">
            <Navbar />
            <main>{children}</main>
          </div>
        </Providers>
        <Toaster richColors position="top-center" />
      </body>
    </html>
  );
}
