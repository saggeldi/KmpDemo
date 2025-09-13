import './Greeting.css';

import { useState, useEffect } from 'react';
import { JSLogo } from '../JSLogo/JSLogo.tsx';
import { Greeting as KotlinGreeting, getMoviesJs } from 'shared';
import type { AnimationEvent } from 'react';

export function Greeting() {
  const greeting = new KotlinGreeting();
  const [isVisible, setIsVisible] = useState<boolean>(false);
  const [isAnimating, setIsAnimating] = useState<boolean>(false);


  useEffect(()=>{
      getMoviesJs(1, "messi", (result)=>{console.log(result)}, (error)=>{console.error(error)})
      },[])

  const handleClick = () => {
    if (isVisible) {
      setIsAnimating(true);
    } else {
      setIsVisible(true);
    }
  };

  const handleAnimationEnd = (event: AnimationEvent<HTMLDivElement>) => {
    if (event.animationName === 'fadeOut') {
      setIsVisible(false);
      setIsAnimating(false);
    }
  };

  return (
    <div className="greeting-container">
      <button onClick={handleClick} className="greeting-button">
        Click me!!!!
      </button>

      {isVisible && (
        <div className={isAnimating ? 'greeting-content fade-out' : 'greeting-content'} onAnimationEnd={handleAnimationEnd}>
          <JSLogo />
          <div>React: {greeting.greet()}</div>
        </div>
      )}
    </div>
  );
}