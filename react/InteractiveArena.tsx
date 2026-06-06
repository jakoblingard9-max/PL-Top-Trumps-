import React, { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { TopTrumpsCard, PlPlayer, PlTeam } from './TopTrumpsCard';

// Real accurate Premier League historical statistics & data
const CLUBS: Record<string, PlTeam> = {
  mancity: {
    name: 'Manchester City',
    badgeId: 43,
    primaryColor: '#6CABDD',
    secondaryColor: '#1C2C5B',
  },
  liverpool: {
    name: 'Liverpool FC',
    badgeId: 14,
    primaryColor: '#C8102E',
    secondaryColor: '#F6EB61',
  },
  arsenal: {
    name: 'Arsenal FC',
    badgeId: 3,
    primaryColor: '#EF0107',
    secondaryColor: '#063672',
  },
  chelsea: {
    name: 'Chelsea FC',
    badgeId: 8,
    primaryColor: '#034694',
    secondaryColor: '#EE242C',
  },
  tottenham: {
    name: 'Tottenham Hotspur',
    badgeId: 6,
    primaryColor: '#132257',
    secondaryColor: '#FFFFFF',
  },
  manunited: {
    name: 'Manchester United',
    badgeId: 1,
    primaryColor: '#DA291C',
    secondaryColor: '#000000',
  },
};

const PLAYERS_DATA: Array<{ player: PlPlayer; team: PlTeam }> = [
  {
    player: {
      name: 'Erling Haaland',
      pid: '223024',
      goals: 101,
      assists: 15,
      speed: 94,
      skill: 89,
    },
    team: CLUBS.mancity,
  },
  {
    player: {
      name: 'Mohamed Salah',
      pid: '118748',
      goals: 157,
      assists: 72,
      speed: 92,
      skill: 93,
    },
    team: CLUBS.liverpool,
  },
  {
    player: {
      name: 'Bukayo Saka',
      pid: '223340',
      goals: 62,
      assists: 58,
      speed: 88,
      skill: 90,
    },
    team: CLUBS.arsenal,
  },
  {
    player: {
      name: 'Cole Palmer',
      pid: '484081',
      goals: 30,
      assists: 22,
      speed: 84,
      skill: 93,
    },
    team: CLUBS.chelsea,
  },
  {
    player: {
      name: 'Heung-min Son',
      pid: '85971',
      goals: 120,
      assists: 64,
      speed: 90,
      skill: 91,
    },
    team: CLUBS.tottenham,
  },
  {
    player: {
      name: 'Bruno Fernandes',
      pid: '141746',
      goals: 81,
      assists: 69,
      speed: 78,
      skill: 92,
    },
    team: CLUBS.manunited,
  },
];

export const InteractiveArena: React.FC = () => {
  // Game state
  const [playerDeck, setPlayerDeck] = useState<typeof PLAYERS_DATA>([]);
  const [aiDeck, setAiDeck] = useState<typeof PLAYERS_DATA>([]);
  const [gameState, setGameState] = useState<'IDLE' | 'DEALING' | 'PLAYING' | 'REVEAL' | 'GAME_OVER'>('IDLE');
  
  const [currentPlayerCard, setCurrentPlayerCard] = useState<typeof PLAYERS_DATA[0] | null>(null);
  const [currentAiCard, setCurrentAiCard] = useState<typeof PLAYERS_DATA[0] | null>(null);
  
  const [activeStat, setActiveStat] = useState<string | null>(null);
  const [roundWinner, setRoundWinner] = useState<'PLAYER' | 'AI' | 'DRAW' | null>(null);
  const [winnerMessage, setWinnerMessage] = useState<string>('');
  
  const [playerWinCount, setPlayerWinCount] = useState(0);
  const [aiWinCount, setAiWinCount] = useState(0);
  
  const [isAiFlipped, setIsAiFlipped] = useState(false);

  // Initialize and shuffle decks
  const startGame = () => {
    setGameState('DEALING');
    setPlayerWinCount(0);
    setAiWinCount(0);
    setActiveStat(null);
    setRoundWinner(null);
    setIsAiFlipped(false);

    // Fair random split of the rosters
    const shuffled = [...PLAYERS_DATA].sort(() => Math.random() - 0.5);
    const half = Math.ceil(shuffled.length / 2);
    const pDeck = shuffled.slice(0, half);
    const aDeck = shuffled.slice(half);

    // Simulate standard dealer routine timing sequence
    setTimeout(() => {
      setPlayerDeck(pDeck);
      setAiDeck(aDeck);
      setCurrentPlayerCard(pDeck[0]);
      setCurrentAiCard(aDeck[0]);
      setGameState('PLAYING');
    }, 1500);
  };

  useEffect(() => {
    // Auto-trigger game on first render
    startGame();
  }, []);

  // Handle player choosing a stat attribute
  const selectStat = async (statLabel: string, value: number) => {
    if (gameState !== 'PLAYING' || activeStat) return;

    const statKey = statLabel.toLowerCase() as 'goals' | 'assists' | 'speed' | 'skill';
    setActiveStat(statKey);
    
    // 1. Trigger AI Card Reveal / 3D Flip Animation
    setIsAiFlipped(true);
    setGameState('REVEAL');

    const aiValue = currentAiCard ? currentAiCard.player[statKey] : 0;

    // Compare values
    setTimeout(() => {
      let winner: 'PLAYER' | 'AI' | 'DRAW' = 'DRAW';
      let msg = '';
      
      if (value > aiValue) {
        winner = 'PLAYER';
        msg = `You Won the Round! ${value} beats ${aiValue}`;
        setPlayerWinCount(prev => prev + 1);
      } else if (value < aiValue) {
        winner = 'AI';
        msg = `AI Wins the Round! ${aiValue} beats ${value}`;
        setAiWinCount(prev => prev + 1);
      } else {
        winner = 'DRAW';
        msg = `Exciting Draw! Both scored ${value}`;
      }

      setRoundWinner(winner);
      setWinnerMessage(msg);
    }, 800);
  };

  // Next round transitions
  const nextRound = () => {
    if (!currentPlayerCard || !currentAiCard) return;

    // Remove the played top card from decks
    const nextPDeck = playerDeck.slice(1);
    const nextADeck = aiDeck.slice(1);

    // Apply cards outcome
    if (roundWinner === 'PLAYER') {
      // Put both cards back of player deck
      nextPDeck.push(currentPlayerCard, currentAiCard);
    } else if (roundWinner === 'AI') {
      nextADeck.push(currentAiCard, currentPlayerCard);
    } else {
      // Return to respective holders
      nextPDeck.push(currentPlayerCard);
      nextADeck.push(currentAiCard);
    }

    // Reset round visual state
    setActiveStat(null);
    setRoundWinner(null);
    setWinnerMessage('');
    setIsAiFlipped(false);

    if (nextPDeck.length === 0 || nextADeck.length === 0) {
      setGameState('GAME_OVER');
      setPlayerDeck(nextPDeck);
      setAiDeck(nextADeck);
    } else {
      setGameState('PLAYING');
      setPlayerDeck(nextPDeck);
      setAiDeck(nextADeck);
      setCurrentPlayerCard(nextPDeck[0]);
      setCurrentAiCard(nextADeck[0]);
    }
  };

  return (
    <div className="min-h-screen bg-slate-950 text-white flex flex-col items-center justify-between p-4 font-sans selection:bg-[#00ff87] selection:text-[#3D195B]">
      
      {/* HEADER BAR */}
      <header className="w-full max-w-5xl flex flex-col md:flex-row justify-between items-center py-4 border-b border-slate-800/80 gap-3">
        <div className="flex items-center space-x-3">
          <div className="w-10 h-10 bg-[#3D195B] rounded-xl flex items-center justify-center border border-[#00ff87]/30 shadow-[0_0_12px_rgba(61,25,91,0.5)]">
            <span className="text-[#00ff87] font-black text-xl">PL</span>
          </div>
          <div>
            <h1 className="text-xl font-black tracking-widest text-[#00ff87]">TOP TRUMPS</h1>
            <p className="text-[10px] text-slate-400 font-medium tracking-wider uppercase">Framer Motion Premium Arena</p>
          </div>
        </div>

        {/* DECKS COUNTERS BAR */}
        <div className="flex items-center space-x-6 bg-slate-900 px-5 py-2.5 rounded-2xl border border-slate-800">
          <div className="text-center">
            <div className="text-[9px] text-slate-400 font-bold uppercase tracking-widest">Your Deck</div>
            <div className="text-lg font-black text-[#00ff87]">{playerDeck.length} <span className="text-xs text-slate-500">cards</span></div>
          </div>
          <div className="h-8 w-[1px] bg-slate-800" />
          <div className="text-center">
            <div className="text-[9px] text-slate-400 font-bold uppercase tracking-widest">AI Deck</div>
            <div className="text-lg font-black text-rose-500">{aiDeck.length} <span className="text-xs text-slate-500">cards</span></div>
          </div>
        </div>
      </header>

      {/* MATCH DUAL PLATFORM (CORE STAGE) */}
      <main className="flex-1 w-full max-w-5xl flex flex-col items-center justify-center my-6">
        
        {/* GAME OVER STATE VIEW */}
        <AnimatePresence mode="wait">
          {gameState === 'GAME_OVER' && (
            <motion.div
              initial={{ opacity: 0, scale: 0.9, y: 30 }}
              animate={{ opacity: 1, scale: 1, y: 0 }}
              exit={{ opacity: 0, scale: 0.95 }}
              className="bg-slate-900 border border-slate-850 p-8 rounded-3xl shadow-2xl max-w-md w-full text-center flex flex-col items-center border-[2px] border-[#00ff87]/20"
            >
              <div className="w-20 h-20 bg-gradient-to-tr from-amber-400 to-yellow-300 rounded-full flex items-center justify-center shadow-[0_0_30px_rgba(251,191,36,0.3)] mb-6">
                <span className="text-4xl">🏆</span>
              </div>
              
              <h2 className="text-2xl font-black text-[#00ff87] tracking-wider uppercase mb-2">
                {playerDeck.length > 0 ? "Champions of England!" : "Runners-Up Medal!"}
              </h2>
              
              <p className="text-slate-300 text-sm mb-6 leading-relaxed">
                {playerDeck.length > 0
                  ? "Outstanding deck manipulation. You outworked the artificial metrics database!"
                  : "The opponent's player attributes were too high. Play again to redeem yourself."}
              </p>

              <div className="w-full grid grid-cols-2 gap-4 mb-6">
                <div className="bg-slate-800/50 p-3 rounded-xl">
                  <span className="block text-[10px] text-slate-400 font-bold uppercase">Total Deck</span>
                  <span className="text-lg font-black text-white">{playerDeck.length} Cards</span>
                </div>
                <div className="bg-slate-800/50 p-3 rounded-xl">
                  <span className="block text-[10px] text-slate-400 font-bold uppercase">Rival Score</span>
                  <span className="text-lg font-black text-rose-500">{aiDeck.length} Cards</span>
                </div>
              </div>

              <button
                onClick={startGame}
                className="w-full bg-[#00ff87] hover:bg-[#00e676] text-[#3D195B] font-black uppercase text-xs tracking-widest py-4 rounded-xl shadow-lg transition-all duration-300 hover:scale-[1.02]"
              >
                Launch Another Match
              </button>
            </motion.div>
          )}

          {gameState === 'DEALING' && (
            <motion.div
              initial={{ opacity: 0 }}
              animate={{ opacity: 1 }}
              exit={{ opacity: 0 }}
              className="text-center flex flex-col items-center"
            >
              {/* High-fidelity Dealer animation mimicry */}
              <div className="relative w-44 h-44 mb-8">
                {[0, 1, 2, 3].map((card, idx) => (
                  <motion.div
                    key={idx}
                    className="absolute inset-0 bg-[#3D195B] border-2 border-white/20 rounded-2xl shadow-xl flex items-center justify-center"
                    style={{ originX: 0.5, originY: 0.5 }}
                    animate={{
                      scale: [1, 1.05, 1],
                      rotate: [idx * -5, idx * 10, idx * -5],
                      x: [0, idx * 30 - 45, 0],
                      y: [0, -idx * 10, 0]
                    }}
                    transition={{
                      repeat: Infinity,
                      duration: 2,
                      delay: idx * 0.15,
                    }}
                  >
                    <span className="text-[#00ff87] font-black text-2xl">🦁</span>
                  </motion.div>
                ))}
              </div>
              <h3 className="text-lg font-extrabold text-[#00ff87] uppercase tracking-widest animate-pulse">Shuffling cards...</h3>
              <p className="text-xs text-slate-400 mt-2">Dealing match packets into Firebase buffers</p>
            </motion.div>
          )}

          {/* ACTIVE PLAYING SCREEN */}
          {(gameState === 'PLAYING' || gameState === 'REVEAL') && currentPlayerCard && currentAiCard && (
            <div className="w-full flex flex-col items-center">
              
              {/* TOP STATUS RIBBON */}
              <div className="h-14 mb-8 text-center flex items-center justify-center">
                <AnimatePresence mode="wait">
                  {winnerMessage ? (
                    <motion.div
                      key="winner"
                      initial={{ opacity: 0, y: -10, scale: 0.95 }}
                      animate={{ opacity: 1, y: 0, scale: 1 }}
                      exit={{ opacity: 0, y: 10 }}
                      className={`px-6 py-2 rounded-full text-xs font-black tracking-widest uppercase border ${
                        roundWinner === 'PLAYER'
                          ? 'bg-[#00ff87]/15 border-[#00ff87] text-[#00ff87] shadow-[0_0_15px_rgba(0,255,135,0.2)]'
                          : roundWinner === 'AI'
                          ? 'bg-rose-500/15 border-rose-500 text-rose-500 shadow-[0_0_15px_rgba(244,63,94,0.2)]'
                          : 'bg-slate-800 border-slate-700 text-slate-300'
                      }`}
                    >
                      {winnerMessage}
                    </motion.div>
                  ) : (
                    <motion.p
                      key="turn"
                      initial={{ opacity: 0 }}
                      animate={{ opacity: 1 }}
                      className="text-xs text-slate-400 font-black tracking-widest uppercase flex items-center gap-2"
                    >
                      <span className="w-2 h-2 rounded-full bg-[#00ff87] animate-ping" />
                      Select a premium Attribute on Saka or Haaland to compare stats
                    </motion.p>
                  )}
                </AnimatePresence>
              </div>

              {/* CARDS ACTION BOARD */}
              <div className="flex flex-col md:flex-row gap-8 items-center justify-center w-full">
                
                {/* 1. PLAYER'S ACTIVE DEALT CARD */}
                <div className="flex flex-col items-center">
                  <span className="text-[10px] text-[#00ff87] font-black tracking-widest uppercase mb-3 bg-[#00ff87]/10 px-3 py-1 rounded-full border border-[#00ff87]/20">
                    YOUR DEALT PLAYER
                  </span>
                  
                  {/* Framer motion deal-in wrapper */}
                  <motion.div
                    key={`player-${currentPlayerCard.player.name}`}
                    initial={{ scale: 0.6, y: 150, rotate: -25, opacity: 0 }}
                    animate={{ scale: 1, y: 0, rotate: 0, opacity: 1 }}
                    transition={{ type: 'spring', stiffness: 80, damping: 15 }}
                    className="perspective-[1000px]"
                  >
                    <TopTrumpsCard
                      player={currentPlayerCard.player}
                      team={currentPlayerCard.team}
                      isShiny={true}
                      activeStat={activeStat}
                      isClickable={!activeStat}
                      onStatSelect={selectStat}
                    />
                  </motion.div>
                </div>

                {/* VS CONNECTOR BADGE */}
                <div className="flex flex-col items-center justify-center p-4">
                  <div className="w-12 h-12 rounded-full bg-slate-900 border-2 border-slate-800 flex items-center justify-center shadow-lg">
                    <span className="text-xs font-black text-slate-400 tracking-tighter">VS</span>
                  </div>
                </div>

                {/* 2. RIVAL AI DEALT CARD WITH 3D FLIP */}
                <div className="flex flex-col items-center">
                  <span className="text-[10px] text-rose-500 font-black tracking-widest uppercase mb-3 bg-rose-500/10 px-3 py-1 rounded-full border border-rose-500/20">
                    RIVAL ATTR DEFENDER
                  </span>

                  {/* 3D Flip Animates Based on Revealed State */}
                  <div className="relative w-72 h-[450px] perspective-[1000px]">
                    <motion.div
                      animate={{ rotateY: isAiFlipped ? 180 : 0 }}
                      transition={{ duration: 0.8, ease: 'easeOut' }}
                      style={{ transformStyle: 'preserve-3d' }}
                      className="relative w-full h-full"
                    >
                      {/* CARD FRONT SIDE (REVEALED PLAYED CARD) */}
                      <div 
                        className="absolute inset-0 w-full h-full backface-hidden"
                        style={{ transform: 'rotateY(180deg)', backfaceVisibility: 'hidden' }}
                      >
                        <TopTrumpsCard
                          player={currentAiCard.player}
                          team={currentAiCard.team}
                          isShiny={false}
                          activeStat={activeStat}
                          isClickable={false}
                        />
                      </div>

                      {/* CARD BACK SIDE (FACEDOWN WAITING STATE) */}
                      <div 
                        className="absolute inset-0 w-full h-full backface-hidden"
                        style={{ backfaceVisibility: 'hidden' }}
                      >
                        <div className="w-full h-full bg-[#3D195B] border-4 border-slate-700/60 rounded-3xl flex flex-col items-center justify-between p-6 shadow-2xl overflow-hidden relative">
                          {/* Inner glowing core */}
                          <div className="absolute inset-0 bg-radial-gradient(ellipse_at_center,rgba(233,0,82,0.15),transparent) pointer-events-none" />
                          
                          {/* Top Crown Emblem decoration */}
                          <div className="w-14 h-14 bg-black/20 rounded-full flex items-center justify-center border border-white/10 shadow-inner z-10">
                            <span className="text-2xl">🦁</span>
                          </div>

                          {/* Center Shield Decal */}
                          <div className="flex flex-col items-center z-10 scale-95 hover:scale-100 transition-transform duration-300">
                            <div className="text-[#00ff87] font-black tracking-widest text-3xl mb-1">TRUMPS</div>
                            <div className="text-white text-[12px] uppercase tracking-widest font-bold opacity-60">Premier League</div>
                          </div>

                          {/* Footer decoration */}
                          <div className="text-[#E90052] font-black text-xs z-10 uppercase tracking-tight bg-black/30 px-3 py-1.5 rounded-full border border-[#E90052]/20">
                            FACEDOWN SHIELD
                          </div>
                        </div>
                      </div>
                    </motion.div>
                  </div>
                </div>

              </div>

              {/* ACTION FOOTER BAR */}
              <div className="mt-10 h-14 flex items-center justify-center">
                {activeStat && (
                  <motion.button
                    initial={{ opacity: 0, y: 15 }}
                    animate={{ opacity: 1, y: 0 }}
                    onClick={nextRound}
                    className="bg-[#00ff87] hover:bg-[#00e676] text-[#3D195B] font-extrabold uppercase text-xs tracking-widest px-8 py-3.5 rounded-xl shadow-lg transition-transform duration-300 hover:scale-[1.03]"
                  >
                    Confirm Next Match Event ➔
                  </motion.button>
                )}
              </div>

            </div>
          )}
        </AnimatePresence>

      </main>

      {/* FOOTER AUDIENCE */}
      <footer className="w-full text-center py-6 border-t border-slate-900 text-slate-500 text-[11px] font-bold tracking-wider uppercase">
        Match Engine v34.4 // Official Co-Creator Jakob Lingard
      </footer>
    </div>
  );
};

export default InteractiveArena;
