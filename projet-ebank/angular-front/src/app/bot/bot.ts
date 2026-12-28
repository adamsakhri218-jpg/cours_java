import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';

@Component({
  imports: [FormsModule],
  selector: 'app-bot',
  styleUrl: './bot.css',
  templateUrl: './bot.html',
})
export class Bot {
  query = '';

  askAgent() {
    // l'appel au chatbot sera ajoute dans la prochaine etape
    console.log(this.query);
  }
}
