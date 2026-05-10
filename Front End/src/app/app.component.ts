import { Component, OnInit } from '@angular/core';
import { RouterOutlet, Router, NavigationEnd, Event as NavigationEvent, RouterModule } from '@angular/router';
import { filter } from 'rxjs/operators';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [RouterOutlet, RouterModule, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {
  title = 'OnlineExam';
  showNavbar = true;
  userRole: string | null = null;
  userId: string | null = null;

  constructor(private router: Router) {}

  ngOnInit() {
    this.router.events.pipe(
      filter((e: NavigationEvent): e is NavigationEnd => e instanceof NavigationEnd)
    ).subscribe((event: NavigationEnd) => {
      this.userRole = localStorage.getItem('role');
      this.userId = localStorage.getItem('userid');
      
      const url = event.urlAfterRedirects || event.url;
      // Hide on login, register, and exam taking page
      const isAuthPage = url.includes('/login') || url.includes('/register');
      const isTakingExam = url.includes('/student/exam/');
      
      this.showNavbar = !(isAuthPage || isTakingExam);
    });
  }

  logout() {
    localStorage.clear();
    this.userRole = null;
    this.userId = null;
    this.router.navigate(['/login']);
  }
}
