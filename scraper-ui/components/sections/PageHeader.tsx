"use client";

interface PageHeaderProps {
  title: string;
  description: string;
}

export default function PageHeader({ title, description }: PageHeaderProps) {
  return (
    <div className="text-center mb-6 sm:mb-8">
      <h1 className="text-2xl sm:text-3xl font-bold text-foreground mb-2">
        {title}
      </h1>
      <p className="text-sm sm:text-base text-muted-foreground">
        {description}
      </p>
    </div>
  );
}
