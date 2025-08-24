"use client";

interface FooterDisclaimerProps {
  text: string;
  linkText: string;
  onLinkClick?: () => void;
}

export default function FooterDisclaimer({
  text,
  linkText,
  onLinkClick,
}: FooterDisclaimerProps) {
  return (
    <div className="text-center mt-8 text-sm text-muted-foreground">
      <p>
        {text}{" "}
        <button
          onClick={onLinkClick}
          className="underline hover:text-foreground transition-colors">
          {linkText}
        </button>
      </p>
    </div>
  );
}
