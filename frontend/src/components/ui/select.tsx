"use client";

import * as React from "react";
import { cn } from "@/lib/utils";

interface SelectProps {
  value?: string;
  onValueChange?: (value: string) => void;
  children: React.ReactNode;
  className?: string;
}

interface SelectTriggerProps {
  children: React.ReactNode;
  className?: string;
  placeholder?: string;
  onClick?: () => void;
  isOpen?: boolean;
}

interface SelectContentProps {
  children: React.ReactNode;
  className?: string;
  isOpen?: boolean;
  onItemClick?: (value: string) => void;
}

interface SelectItemProps {
  value: string;
  children: React.ReactNode;
  className?: string;
  onClick?: () => void;
}

const Select = ({ value, onValueChange, children, className }: SelectProps) => {
  const [isOpen, setIsOpen] = React.useState(false);
  const selectRef = React.useRef<HTMLDivElement>(null);

  const handleTriggerClick = () => {
    setIsOpen(!isOpen);
  };

  const handleItemClick = (itemValue: string) => {
    onValueChange?.(itemValue);
    setIsOpen(false);
  };

  // Fermer le select quand on clique en dehors
  React.useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (
        selectRef.current &&
        !selectRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    };

    if (isOpen) {
      document.addEventListener("mousedown", handleClickOutside);
    }

    return () => {
      document.removeEventListener("mousedown", handleClickOutside);
    };
  }, [isOpen]);

  // Fonction récursive pour traiter les enfants
  const processChildren = (children: React.ReactNode): React.ReactNode => {
    return React.Children.map(children, (child) => {
      if (React.isValidElement(child)) {
        if (child.type === SelectTrigger) {
          return React.cloneElement(child, {
            onClick: handleTriggerClick,
            isOpen,
          } as any);
        }
        if (child.type === SelectContent) {
          return React.cloneElement(child, {
            isOpen,
            onItemClick: handleItemClick,
            children: processChildren((child.props as any).children),
          } as any);
        }
        if (child.type === SelectItem) {
          const itemValue = (child.props as SelectItemProps).value;
          return React.cloneElement(child, {
            onClick: () => handleItemClick(itemValue),
          } as any);
        }
        // Traiter récursivement les enfants des autres composants
        if ((child.props as any).children) {
          return React.cloneElement(child, {
            children: processChildren((child.props as any).children),
          } as any);
        }
      }
      return child;
    });
  };

  return (
    <div ref={selectRef} className={cn("relative", className)}>
      {processChildren(children)}
    </div>
  );
};

const SelectTrigger = React.forwardRef<HTMLButtonElement, SelectTriggerProps>(
  ({ children, className, placeholder, onClick, isOpen, ...props }, ref) => {
    return (
      <button
        ref={ref}
        type="button"
        onClick={onClick}
        className={cn(
          "flex h-10 w-full items-center justify-between rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50",
          className
        )}
        {...props}
      >
        <span className="truncate">{children || placeholder}</span>
        <svg
          className={cn(
            "h-4 w-4 opacity-50 transition-transform",
            isOpen && "rotate-180"
          )}
          fill="none"
          stroke="currentColor"
          viewBox="0 0 24 24"
        >
          <path
            strokeLinecap="round"
            strokeLinejoin="round"
            strokeWidth={2}
            d="M19 9l-7 7-7-7"
          />
        </svg>
      </button>
    );
  }
);
SelectTrigger.displayName = "SelectTrigger";

const SelectContent = React.forwardRef<HTMLDivElement, SelectContentProps>(
  ({ children, className, isOpen, onItemClick, ...props }, ref) => {
    if (!isOpen) return null;

    // Traiter les enfants SelectItem dans le contenu
    const processContentChildren = (
      children: React.ReactNode
    ): React.ReactNode => {
      return React.Children.map(children, (child) => {
        if (React.isValidElement(child)) {
          if (child.type === SelectItem) {
            const itemValue = (child.props as SelectItemProps).value;
            return React.cloneElement(child, {
              onClick: () => onItemClick?.(itemValue),
            } as any);
          }
        }
        return child;
      });
    };

    return (
      <div
        ref={ref}
        className={cn(
          "absolute z-50 w-full mt-1 max-h-60 overflow-auto rounded-md border bg-popover text-popover-foreground shadow-md",
          className
        )}
        {...props}
      >
        {processContentChildren(children)}
      </div>
    );
  }
);
SelectContent.displayName = "SelectContent";

const SelectItem = React.forwardRef<HTMLDivElement, SelectItemProps>(
  ({ value, children, className, onClick, ...props }, ref) => {
    return (
      <div
        ref={ref}
        className={cn(
          "relative flex w-full cursor-pointer select-none items-center rounded-sm py-1.5 px-2 text-sm outline-none hover:bg-accent hover:text-accent-foreground focus:bg-accent focus:text-accent-foreground",
          className
        )}
        onClick={onClick}
        data-value={value}
        {...props}
      >
        {children}
      </div>
    );
  }
);
SelectItem.displayName = "SelectItem";

const SelectValue = ({ children }: { children: React.ReactNode }) => {
  return <>{children}</>;
};

export { Select, SelectTrigger, SelectContent, SelectItem, SelectValue };
