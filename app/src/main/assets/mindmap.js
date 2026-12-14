(function () {
  "use strict";
  var map = document.querySelector(".mindmap");
  if (!map) return;
  var branches = map.querySelector(".map-branches");
  var explanation = map.querySelector(".map-explain");
  if (!branches || !explanation) return;
  var blocks = document.querySelectorAll(".sectionbox .text-block");
  if (!blocks.length) return;
  var buttons = [];
  function show(block, button) {
    var h = document.createElement("h3");
    h.textContent = block.querySelector("h3").textContent;
    explanation.textContent = "";
    explanation.appendChild(h);
    var paragraphs = block.querySelectorAll("p");
    for (var i = 0; i < paragraphs.length; i++) {
      var p = document.createElement("p");
      p.textContent = paragraphs[i].textContent;
      explanation.appendChild(p);
    }
    for (var j = 0; j < buttons.length; j++) {
      buttons[j].setAttribute("aria-pressed", buttons[j] === button ? "true" : "false");
    }
  }
  for (var i = 0; i < blocks.length; i++) {
    (function (block) {
      var heading = block.querySelector("h3");
      if (!heading) return;
      var button = document.createElement("button");
      button.type = "button";
      button.className = "map-node";
      button.textContent = heading.textContent;
      button.setAttribute("aria-pressed", "false");
      button.addEventListener("click", function () { show(block, button); });
      branches.appendChild(button);
      buttons.push(button);
    })(blocks[i]);
  }
  if (buttons.length) buttons[0].click();
})();
