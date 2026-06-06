import React from 'react';

/**
 * Interface representing a Premier League Player for the Top Trumps card.
 */
export interface PlPlayer {
  name: string;
  pid: string; // Premier League Player ID for the portrait image CDN
  goals: number;
  assists: number;
  speed: number;
  skill: number;
}

/**
 * Interface representing a Premier League Club/Team.
 */
export interface PlTeam {
  name: string;
  badgeId: number; // Premier League club badge ID for CDN badge images
  primaryColor: string; // Ex: '#3D195B' (usually hex format)
  secondaryColor: string; // Ex: '#E90052'
}

/**
 * Props for the TopTrumpsCard React Component.
 */
export interface TopTrumpsCardProps {
  player: PlPlayer;
  team: PlTeam;
  isShiny?: boolean; // Activates the dynamic holographic overlay effect
  activeStat?: 'goals' | 'assists' | 'speed' | 'skill' | string | null; // Currently highlighted stat
  isClickable?: boolean; // Controls whether the stats correspond to click events
  onStatSelect?: (statName: string, value: number) => void; // Triggered when a stat row is clicked
}

export const TopTrumpsCard: React.FC<TopTrumpsCardProps> = ({
  player,
  team,
  isShiny = false,
  activeStat = null,
  isClickable = true,
  onStatSelect,
}) => {
  // Safe colors backfalls
  const bgPrimary = team.primaryColor || '#3D195B';
  const bgSecondary = team.secondaryColor || '#E90052';
  const badgeUrl = `https://resources.premierleague.com/premierleague/badges/t${team.badgeId}.png`;
  const portraitUrl = `https://resources.premierleague.com/premierleague/photos/players/250x250/${player.pid}.png`;

  // Stats array to render dynamically with premium icons and keys
  const statsList = [
    { label: 'Goals', key: 'goals', value: player.goals, icon: '⚽' },
    { label: 'Assists', key: 'assists', value: player.assists, icon: '🅰️' },
    { label: 'Speed', key: 'speed', value: player.speed, icon: '⚡' },
    { label: 'Skill', key: 'skill', value: player.skill, icon: '✨' },
  ];

  return (
    <div
      className={`relative w-72 h-[450px] rounded-3xl overflow-hidden shadow-2xl transition-all duration-500 ease-out transform hover:-translate-y-3 hover:rotate-1 hover:shadow-[0_25px_50px_-12px_rgba(61,25,91,0.45)] select-none border-4 ${
        isShiny
          ? 'border-[#00ff87] animate-[pulse_2s_infinite]'
          : 'border-white/80'
      }`}
      style={{
        background: '#0F172A', // Slate background for high-contrast presentation
      }}
    >
      {/* 1. Dynamic Holographic/Shiny Card Shine Sheen */}
      {isShiny && (
        <div 
          className="absolute inset-0 z-30 pointer-events-none mix-blend-color-dodge opacity-60 animate-[shiny-sweep_3.5s_linear_infinite]"
          style={{
            background: 'linear-gradient(105deg, transparent 40%, rgba(255,255,255,0.7) 50%, transparent 60%)',
            backgroundSize: '200% 100%',
          }}
        />
      )}

      {/* Decorative Shiny Stars overlay */}
      {isShiny && (
        <div className="absolute inset-0 z-20 pointer-events-none opacity-40 mix-blend-screen bg-[radial-gradient(#00ff87_1px,transparent_1px)] [background-size:16px_16px]" />
      )}

      <div className="flex flex-col h-full w-full">
        {/* 2. Dynamic Team Header Background (Gradient containing the club colors) */}
        <div
          className="relative w-full h-[190px] flex items-end justify-center overflow-hidden transition-all duration-700"
          style={{
            background: `linear-gradient(135deg, ${bgPrimary} 0%, ${bgSecondary} 100%)`,
          }}
        >
          {/* Faded background badge to add structural premium aesthetic */}
          <img
            src={badgeUrl}
            alt=""
            className="absolute top-2 right-2 w-20 h-20 opacity-15 pointer-events-none filter brightness-0 invert"
          />

          {/* Glowing background aura */}
          <div className="absolute bottom-[-40px] w-48 h-48 bg-white/10 blur-3xl rounded-full" />

          {/* Actionable Small Logo Badge */}
          <div className="absolute top-4 left-4 z-10 w-10 h-10 p-1 bg-white/95 rounded-xl shadow-lg flex items-center justify-center transition-transform hover:scale-110">
            <img
              src={badgeUrl}
              alt={`${team.name} badge`}
              className="w-full h-full object-contain"
              onError={(e) => {
                // Fallback inside react
                (e.target as HTMLImageElement).style.display = 'none';
              }}
            />
          </div>

          {/* High resolution portrait CDN lookup with beautiful drop shadow */}
          <div className="relative z-10 w-44 h-44 flex items-end justify-center transition-all duration-300 hover:scale-105">
            <img
              src={portraitUrl}
              alt={player.name}
              className="w-full h-full object-contain filter drop-shadow-[0_8px_16px_rgba(0,0,0,0.45)]"
              onError={(e) => {
                // Return fallback icon representation
                const target = e.target as HTMLImageElement;
                target.src = "https://resources.premierleague.com/premierleague/photos/players/250x250/photo-missing.png";
              }}
            />
          </div>
        </div>

        {/* 3. Name Bar Header */}
        <div className="w-full bg-[#3D195B] py-2 px-3 shadow-[0_4px_12px_rgba(0,0,0,0.15)] z-10 flex items-center justify-between border-y border-white/5">
          <span className="text-white text-sm font-black tracking-widest uppercase truncate max-w-[70%]">
            {player.name}
          </span>
          <span className="text-[#00ff87] text-[10px] font-bold tracking-tight bg-black/30 px-2 py-0.5 rounded-full uppercase">
            {team.name.split(' ')[0]}
          </span>
        </div>

        {/* 4. Premier League Spec Metrics List Section */}
        <div className="flex-1 bg-slate-900 p-4 flex flex-col justify-between space-y-2">
          {statsList.map((stat) => {
            const isHighlight = activeStat?.toLowerCase() === stat.key;
            
            return (
              <button
                key={stat.key}
                disabled={!isClickable}
                onClick={() => onStatSelect?.(stat.label, stat.value)}
                className={`w-full flex items-center justify-between p-2.5 rounded-xl border text-left transition-all duration-300 ${
                  isHighlight
                    ? 'bg-[#3D195B]/40 border-[#00ff87] text-white shadow-[0_0_15px_rgba(0,255,135,0.25)] scale-[1.03]'
                    : isClickable
                    ? 'bg-slate-800/60 border-slate-700/50 hover:bg-slate-800 hover:border-slate-600 text-slate-200'
                    : 'bg-slate-800/40 border-slate-800/40 text-slate-450'
                }`}
              >
                {/* Metric Label & Icon */}
                <div className="flex items-center space-x-3.5">
                  <span className="text-lg transition-transform duration-300 group-hover:scale-110">
                    {stat.icon}
                  </span>
                  <span className={`text-xs font-bold tracking-wider uppercase ${
                    isHighlight ? 'text-[#00ff87]' : 'text-slate-300'
                  }`}>
                    {stat.label}
                  </span>
                </div>

                {/* Score badge with glowing effect */}
                <div className="flex items-center space-x-2">
                  <div
                    className={`text-md font-black px-3 py-1 rounded-lg transition-all duration-300 ${
                      isHighlight
                        ? 'bg-[#00ff87] text-[#3D195B] font-extrabold shadow-[0_0_10px_rgba(0,255,135,0.6)]'
                        : 'bg-slate-700 text-white'
                    }`}
                  >
                    {stat.value}
                  </div>
                </div>
              </button>
            );
          })}
        </div>
      </div>

      {/* Tailwind Specific Keyframes Injector */}
      <style>{`
        @keyframes shiny-sweep {
          0% {
            background-position: -200% 0%;
          }
          100% {
            background-position: 200% 0%;
          }
        }
      `}</style>
    </div>
  );
};

export default TopTrumpsCard;
