import type { LucideIcon } from 'lucide-react'

interface StatCardProps {
    title: string
    value: number | string | null
    icon: LucideIcon
    color: string
    description: string
}

function StatCard({
                      title,
                      value,
                      icon: Icon,
                      color,
                      description
                  }: StatCardProps) {

    return (
        <div
            className="relative min-h-32 overflow-hidden
                       rounded-xl border border-white/15
                       p-4 backdrop-blur-xl transition-all
                       duration-300 hover:-translate-y-1
                       hover:shadow-xl"
            style={{
                background: `linear-gradient(
                    135deg,
                    ${color}45,
                    ${color}95
                )`,
                boxShadow: `0 4px 20px ${color}20`
            }}
        >

            <p className="text-sm font-medium text-white">
                {title}
            </p>

            <div className="mt-3 flex items-center
                            justify-between gap-2">

                <p className="text-2xl font-bold text-white">
                    {value ?? '—'}
                </p>

                <Icon
                    size={32}
                    className="shrink-0 text-white/60"
                />

            </div>

            <p className="mt-3 text-xs text-white/70">
                {description}
            </p>

        </div>
    )
}

export default StatCard