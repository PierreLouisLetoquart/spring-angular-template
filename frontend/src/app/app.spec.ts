import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { authInterceptor, errorInterceptor, loggingInterceptor } from './interceptors';

describe('App', () => {
  let httpTesting: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [
        provideHttpClient(
          withInterceptors([authInterceptor, loggingInterceptor, errorInterceptor]),
        ),
        provideHttpClientTesting(),
      ],
    }).compileComponents();
    httpTesting = TestBed.inject(HttpTestingController);
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should display api and health status', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();

    const helloReq = httpTesting.expectOne('/api/hello');
    helloReq.flush('Hello, World!');

    const healthReq = httpTesting.expectOne('/actuator/health');
    healthReq.flush({ status: 'UP' });

    fixture.detectChanges();

    const pre = fixture.nativeElement.querySelector('pre') as HTMLElement;
    expect(pre.textContent).toContain('Hello, World!');
    expect(pre.textContent).toContain('UP');
  });
});
