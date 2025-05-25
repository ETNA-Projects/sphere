import { useEffect, useMemo, useState } from "react";
import { motion } from "framer-motion";
import { MoveRight, LogIn } from "lucide-react";
import { Button } from "@/components/ui/button";
import Link from "next/link";
import { WEB_ROUTES } from "@/constants/routes";

function Hero() {
  const [titleNumber, setTitleNumber] = useState(0);
  const titles = useMemo(
    () => ["intelligent", "moderne", "innovant", "efficace", "intuitif"],
    []
  );

  useEffect(() => {
    const timeoutId = setTimeout(() => {
      if (titleNumber === titles.length - 1) {
        setTitleNumber(0);
      } else {
        setTitleNumber(titleNumber + 1);
      }
    }, 2000);
    return () => clearTimeout(timeoutId);
  }, [titleNumber, titles]);

  return (
    <div className="w-full">
      <div className="container mx-auto">
        <div className="flex gap-8 py-20 lg:py-40 items-center justify-center flex-col">
          <div>
            <Button variant="secondary" size="sm" className="gap-4">
              Découvrez notre plateforme <MoveRight className="w-4 h-4" />
            </Button>
          </div>
          <div className="flex gap-4 flex-col">
            <h1 className="text-5xl md:text-7xl max-w-2xl tracking-tighter text-center font-regular">
              <span className="text-primary">Sphere est</span>
              <span className="relative flex w-full justify-center overflow-hidden text-center md:pb-4 md:pt-1">
                &nbsp;
                {titles.map((title, index) => (
                  <motion.span
                    key={index}
                    className="absolute font-semibold text-primary"
                    initial={{ opacity: 0, y: "-100" }}
                    transition={{ type: "spring", stiffness: 50 }}
                    animate={
                      titleNumber === index
                        ? {
                            y: 0,
                            opacity: 1,
                          }
                        : {
                            y: titleNumber > index ? -150 : 150,
                            opacity: 0,
                          }
                    }
                  >
                    {title}
                  </motion.span>
                ))}
              </span>
            </h1>

            <p className="text-lg md:text-xl leading-relaxed tracking-tight text-muted-foreground max-w-2xl text-center">
              Gérer ses études aujourd'hui est déjà un défi. Inutile de
              compliquer davantage les choses avec des outils dépassés et
              inefficaces. Sphere simplifie la vie des étudiants et des
              professeurs, en rendant l'apprentissage plus intelligent, plus
              fluide et plus motivant que jamais.
            </p>
          </div>
          <div className="flex flex-row gap-3">
            <Link href="/login">
              <Button size="lg" className="gap-4" variant="outline">
                Se connecter <LogIn className="w-4 h-4" />
              </Button>
            </Link>
            <Link href="/register">
              <Button size="lg" className="gap-4">
                S'inscrire <MoveRight className="w-4 h-4" />
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
}

export { Hero };
